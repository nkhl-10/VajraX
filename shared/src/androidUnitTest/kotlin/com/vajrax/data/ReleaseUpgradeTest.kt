package com.vajrax.data

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.vajrax.data.local.VajraDatabase
import com.vajrax.data.repository.DataRepositoryImpl
import com.vajrax.data.repository.GoalRepositoryImpl
import com.vajrax.data.repository.PracticeRepositoryImpl
import com.vajrax.data.repository.ProfileRepositoryImpl
import com.vajrax.data.repository.ReflectionRepositoryImpl
import com.vajrax.data.repository.SettingsRepositoryImpl
import com.vajrax.data.repository.TemplateRepositoryImpl
import com.vajrax.data.repository.TrackerRepositoryImpl
import com.vajrax.domain.FixedClock
import com.vajrax.domain.model.ActionStatus
import com.vajrax.domain.repository.ReflectionPeriod
import com.vajrax.domain.usecase.RoutineManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * People who installed release 1.0 must keep every habit, check-in, note, goal and reflection
 * when they update to any later release.
 *
 * `release_1_0_user_db.sql` is a database made by the 1.0 code (schema version 3) and is FROZEN:
 * never edit or regenerate it. When a release changes `VajraDatabase.sq`, add the next migration
 * (`3.sqm` for version 3 -> 4, and so on; never edit a migration that has shipped). These tests
 * then run that migration on the 1.0 data and fail if the result differs from a fresh install or
 * if the current code cannot read and use the old data.
 */
class ReleaseUpgradeTest {

    @Test
    fun theSchemaNeverGoesBelowTheReleasedVersion() {
        assertTrue(
            VajraDatabase.Schema.version >= RELEASE_1_0_SCHEMA_VERSION,
            "Schema.version went below the version release 1.0 shipped with: SQLite would refuse to open old databases"
        )
    }

    @Test
    fun anUpdatedReleaseOneDatabaseMatchesAFreshInstall() {
        val upgraded = upgradedReleaseOneDatabase()
        val fresh = File.createTempFile("vx-fresh", ".db").apply { deleteOnExit() }
        JdbcSqliteDriver("jdbc:sqlite:${fresh.absolutePath}").use { VajraDatabase.Schema.synchronous().create(it) }

        val expected = connect(fresh).use { it.schemaShape() }
        val actual = connect(upgraded).use { it.schemaShape() }
        assertEquals(
            expected,
            actual,
            "A 1.0 database after migration differs from a fresh install: VajraDatabase.sq changed without a matching N.sqm migration"
        )
    }

    @Test
    fun anUpdatedReleaseOneUserKeepsAllData() = runTest {
        val before = connect(releaseOneDatabase()).use { it.userDataCounts() }
        val file = upgradedReleaseOneDatabase()
        assertEquals(before, connect(file).use { it.userDataCounts() }, "A migration lost or duplicated user data")

        val driver = JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}")
        val db = VajraDatabase(driver)
        val clock = FixedClock(LocalDateTime(LocalDate(2026, 12, 20), LocalTime(9, 0)))
        val practices = PracticeRepositoryImpl(db)
        val trackers = TrackerRepositoryImpl(db, practices)
        val templates = TemplateRepositoryImpl(db)
        val settings = SettingsRepositoryImpl(db)
        val profiles = ProfileRepositoryImpl(db)
        val routine = RoutineManager(practices, trackers, templates, settings, profiles, clock)

        // The app starts the way it does after an update from the store, 13 days after its last use.
        routine.startup()

        assertEquals("true", settings.get("onboarding_done"), "An updated user must not see onboarding again")
        assertEquals("Asha", profiles.getProfile()?.displayName)
        val tracker = assertNotNull(trackers.getActiveTracker(), "The 1.0 routine must still be active")
        val titles = practices.getTrackerHabits(tracker.id).map { it.title }
        assertTrue("Wake up at 6" in titles, "A renamed habit must keep its name: $titles")
        assertTrue("Plan the day" !in titles, "An archived habit must stay archived: $titles")

        val week = practices.getRange(LocalDate(2026, 12, 1), LocalDate(2026, 12, 7))
        assertEquals(21, week.count { it.status == ActionStatus.COMPLETE })
        assertEquals(3, week.count { it.status == ActionStatus.SKIPPED })
        assertTrue(week.any { it.note == "Felt great — सुबह जल्दी उठा" }, "Notes, including non-Latin text, must survive")

        assertEquals(listOf("20 mornings"), GoalRepositoryImpl(db).observeGoals().first().map { it.title })
        val reflection = ReflectionRepositoryImpl(db).observeReflection(ReflectionPeriod.WEEK, LocalDate(2026, 11, 30)).first()
        assertEquals("Woke up early 5 days", reflection?.achievements)

        // Profile › Export my data reads every table the user owns.
        val export = DataRepositoryImpl(db).exportJson("2026-12-20T09:00:00")
        assertTrue("Wake up at 6" in export && "20 mornings" in export && "Phone away by 10" in export)

        // Today works on the old data: the day is planned and a check-in is saved.
        routine.materialize()
        val today = practices.getRange(LocalDate(2026, 12, 20), LocalDate(2026, 12, 20))
        assertTrue(today.isNotEmpty(), "Today must be planned for an updated user")
        routine.complete(today.first().id)
        assertEquals(ActionStatus.COMPLETE, practices.getOccurrence(today.first().id)?.status)
        driver.close()
    }

    /** A copy of the frozen 1.0 database. */
    private fun releaseOneDatabase(): File {
        val file = File.createTempFile("vx-release-1_0", ".db").apply { deleteOnExit() }
        val script = javaClass.classLoader!!.getResource(FIXTURE)!!.readText().replace("\r\n", "\n")
        connect(file).use { c ->
            c.createStatement().use { st ->
                script.split("\n-- @@\n")
                    .filter { chunk -> chunk.lines().any { it.isNotBlank() && !it.trimStart().startsWith("--") } }
                    .forEach { st.execute(it) }
            }
        }
        return file
    }

    /** The frozen 1.0 database after the update's migrations, as AndroidSqliteDriver runs them. */
    private fun upgradedReleaseOneDatabase(): File {
        val file = releaseOneDatabase()
        JdbcSqliteDriver("jdbc:sqlite:${file.absolutePath}").use {
            VajraDatabase.Schema.synchronous().migrate(it, RELEASE_1_0_SCHEMA_VERSION, VajraDatabase.Schema.version)
        }
        return file
    }

    private fun connect(file: File): Connection = DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")

    /** Tables with their columns (order-free, since ALTER TABLE appends) and the indexes. */
    private fun Connection.schemaShape(): Map<String, Set<String>> {
        val tables = strings("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'")
        val shape = tables.associateWith { table ->
            rows("PRAGMA table_info('$table')").map { r ->
                // name type notnull default pk
                "${r[1]} ${r[2]?.uppercase()} notnull=${r[3]} default=${r[4]} pk=${r[5]}"
            }.toSet()
        }
        val indexes = rows("SELECT name, sql FROM sqlite_master WHERE type = 'index' AND sql IS NOT NULL")
            .map { "${it[0]}: ${it[1]?.replace(Regex("\\s+"), " ")}" }
            .toSet()
        return shape + ("<indexes>" to indexes)
    }

    private fun Connection.userDataCounts(): Map<String, Long> = USER_TABLES.associateWith { table ->
        rows("SELECT COUNT(*) FROM $table").single()[0]!!.toLong()
    }

    private fun Connection.strings(sql: String): List<String> = rows(sql).map { it[0]!! }

    private fun Connection.rows(sql: String): List<List<String?>> = createStatement().use { st ->
        st.executeQuery(sql).use { rs ->
            val columns = rs.metaData.columnCount
            buildList { while (rs.next()) add((1..columns).map { rs.getString(it) }) }
        }
    }

    private companion object {
        /** `VajraDatabase.Schema.version` in release 1.0 (versionCode 1). Never change it. */
        const val RELEASE_1_0_SCHEMA_VERSION = 3L
        const val FIXTURE = "release_1_0_user_db.sql"
        val USER_TABLES = listOf(
            "UserSessionEntity",
            "UserTemplateEntity",
            "PracticeEntity",
            "ActionRecordEntity",
            "SettingEntity",
            "GoalEntity",
            "GoalHabitEntity",
            "ReflectionEntity"
        )
    }
}
