-- FROZEN TEST FIXTURE: a VAJRAX database exactly as release 1.0 (schema version 3) leaves it.
-- Made once by the 1.0 code (RoutineManager, repositories): profile, active Morning Discipline routine,
-- a renamed and an archived habit, 7 days of check-ins (done, skipped, pending, a note in Hindi),
-- a goal and a weekly reflection. ReleaseUpgradeTest migrates it to the current schema.
-- NEVER edit or regenerate this file: it stands for the phones of real 1.0 users.
-- Statements are separated by lines reading "-- @@".
-- @@
CREATE TABLE ActionRecordEntity (
    id TEXT NOT NULL PRIMARY KEY,
    practiceId TEXT NOT NULL,
    date TEXT NOT NULL, -- "YYYY-MM-DD" in the user's local time zone
    scheduledTime TEXT, -- "HH:mm"
    status TEXT NOT NULL, -- 'PENDING', 'ONGOING', 'COMPLETE', 'MINIMUM', 'SKIPPED', 'MISSED', 'SNOOZED'
    completedAt TEXT, -- ISO-8601 instant
    durationMinutes INTEGER,
    value REAL,
    note TEXT,
    skipReason TEXT,
    updatedAt TEXT,
    FOREIGN KEY (practiceId) REFERENCES PracticeEntity(id) ON DELETE CASCADE
);
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-01','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-01','06:00','COMPLETE','2026-12-01T21:00:00Z',5,NULL,NULL,NULL,'2026-12-01T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-01','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-01','06:05','COMPLETE','2026-12-01T21:00:00Z',5,NULL,NULL,NULL,'2026-12-01T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-01','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-01','06:10','COMPLETE','2026-12-01T21:00:00Z',5,NULL,NULL,NULL,'2026-12-01T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-01','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-01','06:15','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-01','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-01','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c_2026-12-01','hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c','2026-12-01','06:45','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-02','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-02','06:00','COMPLETE','2026-12-02T21:00:00Z',5,NULL,NULL,NULL,'2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-02','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-02','06:05','COMPLETE','2026-12-02T21:00:00Z',5,NULL,NULL,NULL,'2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-02','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-02','06:10','COMPLETE','2026-12-02T21:00:00Z',5,NULL,NULL,NULL,'2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-02','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-02','06:15','SKIPPED',NULL,NULL,NULL,NULL,'Travel','2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-02','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-02','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c_2026-12-02','hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c','2026-12-02','06:45','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-02T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-03','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-03','06:00','COMPLETE','2026-12-03T21:00:00Z',5,NULL,'Felt great — सुबह जल्दी उठा',NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-03','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-03','06:05','COMPLETE','2026-12-03T21:00:00Z',5,NULL,NULL,NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-03','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-03','06:10','COMPLETE','2026-12-03T21:00:00Z',5,NULL,NULL,NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-03','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-03','06:15','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-03','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-03','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c_2026-12-03','hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c','2026-12-03','06:45','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-03T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-04','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-04','06:00','COMPLETE','2026-12-04T21:00:00Z',5,NULL,NULL,NULL,'2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-04','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-04','06:05','COMPLETE','2026-12-04T21:00:00Z',5,NULL,NULL,NULL,'2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-04','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-04','06:10','COMPLETE','2026-12-04T21:00:00Z',5,NULL,NULL,NULL,'2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-04','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-04','06:15','SKIPPED',NULL,NULL,NULL,NULL,'Travel','2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-04','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-04','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c_2026-12-04','hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c','2026-12-04','06:45','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-04T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-05','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-05','06:00','COMPLETE','2026-12-05T21:00:00Z',5,NULL,NULL,NULL,'2026-12-05T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-05','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-05','06:05','COMPLETE','2026-12-05T21:00:00Z',5,NULL,NULL,NULL,'2026-12-05T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-05','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-05','06:10','COMPLETE','2026-12-05T21:00:00Z',5,NULL,NULL,NULL,'2026-12-05T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-05','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-05','06:15','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-05T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-05','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-05','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-05T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-06','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-06','06:00','COMPLETE','2026-12-06T21:00:00Z',5,NULL,NULL,NULL,'2026-12-06T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-06','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-06','06:05','COMPLETE','2026-12-06T21:00:00Z',5,NULL,NULL,NULL,'2026-12-06T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-06','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-06','06:10','COMPLETE','2026-12-06T21:00:00Z',5,NULL,NULL,NULL,'2026-12-06T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-06','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-06','06:15','SKIPPED',NULL,NULL,NULL,NULL,'Travel','2026-12-06T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-06','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-06','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-06T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c_2026-12-07','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c','2026-12-07','06:00','COMPLETE','2026-12-07T21:00:00Z',5,NULL,NULL,NULL,'2026-12-07T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659_2026-12-07','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659','2026-12-07','06:05','COMPLETE','2026-12-07T21:00:00Z',5,NULL,NULL,NULL,'2026-12-07T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e_2026-12-07','hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e','2026-12-07','06:10','COMPLETE','2026-12-07T21:00:00Z',5,NULL,NULL,NULL,'2026-12-07T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_fc120efa-a060-4bf9-8662-936d8334b3de_2026-12-07','hab_fc120efa-a060-4bf9-8662-936d8334b3de','2026-12-07','06:15','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-07T21:00:00Z');
-- @@
INSERT INTO "ActionRecordEntity" VALUES('occ_hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b_2026-12-07','hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b','2026-12-07','06:30','PENDING',NULL,NULL,NULL,NULL,NULL,'2026-12-07T21:00:00Z');
-- @@
CREATE TABLE BookIdeaEntity (
    id TEXT NOT NULL PRIMARY KEY,
    bookTitle TEXT NOT NULL,
    author TEXT NOT NULL,
    idea TEXT NOT NULL,
    practicalApplication TEXT NOT NULL,
    isExperimentActive INTEGER NOT NULL DEFAULT 0,
    experimentDaysLeft INTEGER,
    createdAt TEXT NOT NULL
);
-- @@
CREATE TABLE EvidenceEntity (
    id TEXT NOT NULL PRIMARY KEY,
    actionRecordId TEXT NOT NULL,
    reflectionRating TEXT, -- 'EASY', 'OKAY', 'HARD'
    note TEXT,
    mediaPath TEXT,
    createdAt TEXT NOT NULL,
    FOREIGN KEY (actionRecordId) REFERENCES ActionRecordEntity(id) ON DELETE CASCADE
);
-- @@
CREATE TABLE GoalEntity (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    targetType TEXT NOT NULL DEFAULT 'COMPLETIONS', -- COMPLETIONS | RATE
    targetValue REAL NOT NULL,
    startDate TEXT NOT NULL,
    endDate TEXT,
    status TEXT NOT NULL DEFAULT 'ACTIVE',
    createdAt TEXT NOT NULL
);
-- @@
INSERT INTO "GoalEntity" VALUES('goal_release_1_0','20 mornings',NULL,'COMPLETIONS',20.0,'2026-12-01',NULL,'ACTIVE','2026-12-07T21:00:00');
-- @@
CREATE TABLE GoalHabitEntity (
    goalId TEXT NOT NULL,
    habitId TEXT NOT NULL,
    contributionWeight REAL NOT NULL DEFAULT 1,
    PRIMARY KEY (goalId, habitId)
);
-- @@
INSERT INTO "GoalHabitEntity" VALUES('goal_release_1_0','hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c',1.0);
-- @@
INSERT INTO "GoalHabitEntity" VALUES('goal_release_1_0','hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659',1.0);
-- @@
CREATE TABLE LifePathEntity (
    id TEXT NOT NULL PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT,
    isActive INTEGER NOT NULL DEFAULT 0
);
-- @@
INSERT INTO "LifePathEntity" VALUES('high_performance','High Performance','Deep focus, physical vigor, competence, and relentless execution.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('self_mastery','Self-Mastery','Self-respect, emotional discipline, strong boundaries, and autonomy.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('scholar','Scholar','Reading, rigorous learning, intellectual depth, and critical thinking.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('wealth_builder','Wealth Builder','High-value skills, career growth, financial discipline, and long-term leverage.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('balanced_life','Balanced Life','Holistic health, deep relationships, work-life equilibrium, and calmness.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('creator','Creator','Deep craft, consistent creative output, focus blocks, and experimentation.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('mindful_life','Mindful Life','Awareness, emotional regulation, presence, and intentional reflection.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('purpose_driven','Purpose-Driven','Core values, duty, community contribution, and meaningful impact.',0);
-- @@
INSERT INTO "LifePathEntity" VALUES('custom_life','Custom Architecture','Fully personalized path designed by you.',0);
-- @@
CREATE TABLE PatternInsightEntity (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    recommendation TEXT NOT NULL,
    isApplied INTEGER NOT NULL DEFAULT 0,
    createdAt TEXT NOT NULL
);
-- @@
CREATE TABLE PracticeEntity (
    id TEXT NOT NULL PRIMARY KEY,
    principleId TEXT,
    title TEXT NOT NULL,
    targetDurationMinutes INTEGER NOT NULL,
    minimumDurationMinutes INTEGER NOT NULL,
    preferredTime TEXT, -- "HH:mm"
    trackingMode TEXT NOT NULL, -- 'MANUAL', 'PASSIVE', 'TIMER', 'HYBRID'
    isActive INTEGER NOT NULL DEFAULT 1,
    trackerId TEXT,
    category TEXT NOT NULL DEFAULT 'General',
    icon TEXT NOT NULL DEFAULT 'check',
    color TEXT NOT NULL DEFAULT 'indigo',
    habitType TEXT NOT NULL DEFAULT 'BOOLEAN', -- BOOLEAN | COUNT | DURATION | VALUE
    targetValue REAL NOT NULL DEFAULT 1,
    unit TEXT,
    scheduleType TEXT NOT NULL DEFAULT 'DAILY', -- DAILY | WEEKDAYS | WEEKLY_TARGET | INTERVAL
    scheduleDays TEXT NOT NULL DEFAULT '1,2,3,4,5,6,7', -- ISO day numbers, 1 = Monday
    weeklyTarget INTEGER NOT NULL DEFAULT 0,
    intervalDays INTEGER NOT NULL DEFAULT 1,
    reminderEnabled INTEGER NOT NULL DEFAULT 0,
    reminderTime TEXT,
    startDate TEXT, -- "YYYY-MM-DD"
    archivedAt TEXT, -- "YYYY-MM-DD", not scheduled from this date on
    sortOrder INTEGER NOT NULL DEFAULT 0,
    createdAt TEXT,
    FOREIGN KEY (principleId) REFERENCES PrincipleEntity(id) ON DELETE SET NULL
);
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_f11f9650-5b5e-4e58-b98c-771bfc18c16c',NULL,'Wake up at 6',5,1,'06:00','MANUAL',1,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Routine','sunrise','amber','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:00','2026-12-01',NULL,0,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_17323ff3-c3f2-4696-8b03-eeaf8f74a659',NULL,'Drink a glass of water',5,1,'06:05','MANUAL',1,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Health','droplet','sky','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:05','2026-12-01',NULL,1,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_a7ad8ab0-c011-43d2-99ec-12d513fd640e',NULL,'Make your bed',5,1,'06:10','MANUAL',1,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Routine','check','indigo','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:10','2026-12-01',NULL,2,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_fc120efa-a060-4bf9-8662-936d8334b3de',NULL,'Meditation / breathing',10,3,'06:15','TIMER',1,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Mind','leaf','teal','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:15','2026-12-01',NULL,3,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_98f8b5d3-2bd7-4f33-9d35-7a0880affe3b',NULL,'Light stretching / mobility',15,5,'06:30','MANUAL',1,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Fitness','activity','emerald','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:30','2026-12-01',NULL,4,'2026-12-01T09:00:00Z');
-- @@
INSERT INTO "PracticeEntity" VALUES('hab_7b7b1d78-b4eb-46a3-a481-4b4ebeec8c3c',NULL,'Plan the day',10,3,'06:45','MANUAL',0,'trk_095ae183-f06f-4175-ada2-f3959b0b84f7','Growth','pen','violet','BOOLEAN',1.0,NULL,'DAILY','1,2,3,4,5,6,7',3,2,0,'06:45','2026-12-01','2026-12-05',5,'2026-12-01T09:00:00Z');
-- @@
CREATE TABLE PrincipleEntity (
    id TEXT NOT NULL PRIMARY KEY,
    lifePathId TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    FOREIGN KEY (lifePathId) REFERENCES LifePathEntity(id) ON DELETE CASCADE
);
-- @@
CREATE TABLE ReflectionEntity (
    id TEXT NOT NULL PRIMARY KEY,
    periodType TEXT NOT NULL, -- WEEK | MONTH
    periodStart TEXT NOT NULL,
    achievements TEXT NOT NULL DEFAULT '',
    obstacles TEXT NOT NULL DEFAULT '',
    nextActions TEXT NOT NULL DEFAULT '',
    createdAt TEXT NOT NULL,
    updatedAt TEXT NOT NULL
);
-- @@
INSERT INTO "ReflectionEntity" VALUES('refl_week_2026-11-30','WEEK','2026-11-30','Woke up early 5 days','Late nights','Phone away by 10','2026-12-07T21:00:00','2026-12-07T21:00:00');
-- @@
CREATE TABLE SettingEntity (
    key TEXT NOT NULL PRIMARY KEY,
    value TEXT NOT NULL
);
-- @@
INSERT INTO "SettingEntity" VALUES('template_library_version','4');
-- @@
INSERT INTO "SettingEntity" VALUES('onboarding_done','true');
-- @@
INSERT INTO "SettingEntity" VALUES('onboarding_progress','');
-- @@
INSERT INTO "SettingEntity" VALUES('last_materialized_date','2026-12-07');
-- @@
CREATE TABLE SyncMeta (
    entity TEXT NOT NULL,
    entityId TEXT NOT NULL,
    updatedAt INTEGER NOT NULL, -- change time of the version this device has
    version INTEGER NOT NULL,   -- server version of that change
    PRIMARY KEY (entity, entityId)
);
-- @@
CREATE TABLE SyncOutbox (
    entity TEXT NOT NULL,
    entityId TEXT NOT NULL,
    changedAt INTEGER NOT NULL, -- epoch ms of the latest local change
    PRIMARY KEY (entity, entityId)
);
-- @@
CREATE TABLE SyncState (
    id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1),
    enabled INTEGER NOT NULL DEFAULT 0,  -- 1 while signed in
    applying INTEGER NOT NULL DEFAULT 0, -- 1 while writing downloaded records
    cursor INTEGER NOT NULL DEFAULT 0,   -- last server version pulled
    deviceId TEXT NOT NULL,
    lastSyncAt INTEGER
);
-- @@
CREATE TABLE TemplateEntity (
    id TEXT NOT NULL PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    taskCount INTEGER NOT NULL DEFAULT 5,
    frequency TEXT NOT NULL DEFAULT 'Daily',
    author TEXT,
    isCommunity INTEGER NOT NULL DEFAULT 0,
    isBookmarked INTEGER NOT NULL DEFAULT 0,
    isCustom INTEGER NOT NULL DEFAULT 0,
    category TEXT NOT NULL DEFAULT 'General',
    durationDays INTEGER NOT NULL DEFAULT 30,
    isDraft INTEGER NOT NULL DEFAULT 0,
    recommendedFor TEXT,
    updatedAt TEXT
);
-- @@
INSERT INTO "TemplateEntity" VALUES('morning_discipline','Morning Discipline','Build a structured morning routine',6,'Daily',NULL,0,0,0,'Morning',30,0,'Anyone who wants a calm, consistent start','');
-- @@
INSERT INTO "TemplateEntity" VALUES('deep_work_block','Deep Work Block','Lock in focus and maximize high-output hours',4,'Daily',NULL,0,0,0,'Work',30,0,'Developers, writers and makers','');
-- @@
INSERT INTO "TemplateEntity" VALUES('30_day_challenge','30-Day Challenge','A rigorous month-long discipline protocol',8,'30 days',NULL,0,0,0,'Challenge',30,0,'A committed month of discipline','');
-- @@
INSERT INTO "TemplateEntity" VALUES('6am_routine','6 AM Routine','Wake up early and win the morning',5,'Daily',NULL,0,0,0,'Morning',30,0,'Early risers and night owls who want to change','');
-- @@
INSERT INTO "TemplateEntity" VALUES('evening_wind_down','Evening Wind Down','Slow down your mind for deep, restful recovery',4,'Daily',NULL,1,0,0,'Evening',30,0,'Better sleep and a calmer evening','');
-- @@
INSERT INTO "TemplateEntity" VALUES('fitness_starter_pack','Fitness Starter Pack','Essential daily habits for athletic consistency',5,'Daily',NULL,1,0,0,'Fitness',30,0,'Getting fit without overthinking it','');
-- @@
INSERT INTO "TemplateEntity" VALUES('balanced_daily_routine','Balanced Daily Routine','A complete day that balances health, focused work and rest.',21,'Daily',NULL,0,0,0,'Daily',30,0,'Anyone who wants a full daily rhythm','');
-- @@
INSERT INTO "TemplateEntity" VALUES('simple_daily_routine','Simple Daily Routine','Only the essentials, so the routine survives busy days.',16,'Daily',NULL,0,0,0,'Daily',30,0,'Beginners and busy schedules','');
-- @@
INSERT INTO "TemplateEntity" VALUES('30_minute_morning_routine','30-Minute Morning Routine','Wake, hydrate, move and plan in about 30 minutes.',6,'Daily',NULL,0,0,0,'Morning',30,0,'People with short mornings','');
-- @@
INSERT INTO "TemplateEntity" VALUES('productive_morning_routine','Productive Morning Routine','A longer morning that front-loads your most important work.',10,'Daily',NULL,0,0,0,'Morning',30,0,'Professionals and early starters','');
-- @@
INSERT INTO "TemplateEntity" VALUES('night_routine','Night Routine','Wind down, prepare for tomorrow and protect your sleep.',7,'Daily',NULL,0,0,0,'Evening',30,0,'Anyone who sleeps poorly','');
-- @@
INSERT INTO "TemplateEntity" VALUES('fitness_routine','Fitness Routine','Training, recovery and fuel for steady physical progress.',13,'Daily',NULL,0,0,0,'Fitness',30,0,'Gym-goers and athletes','');
-- @@
INSERT INTO "TemplateEntity" VALUES('healthy_lifestyle','Healthy Lifestyle','Hydration, movement, meals and sleep in one routine.',12,'Daily',NULL,0,0,0,'Health',30,0,'A healthier everyday life','');
-- @@
INSERT INTO "TemplateEntity" VALUES('mindfulness_mental_wellness','Mindfulness & Mental Wellness','Short practices for calm, clarity and emotional balance.',12,'Daily',NULL,0,0,0,'Mind',30,0,'Stress relief and focus','');
-- @@
INSERT INTO "TemplateEntity" VALUES('student_study_routine','Student Study Routine','Structured study blocks with revision and breaks.',16,'Daily',NULL,0,0,0,'Study',30,0,'Students and exam preparation','');
-- @@
INSERT INTO "TemplateEntity" VALUES('work_productivity_routine','Work Productivity Routine','Deep work, planning and shutdown for high-output days.',14,'Daily',NULL,0,0,0,'Work',30,0,'Knowledge workers','');
-- @@
INSERT INTO "TemplateEntity" VALUES('reading_learning','Reading & Learning','Daily reading and note-taking that compounds over time.',6,'Daily',NULL,0,0,0,'Study',30,0,'Lifelong learners','');
-- @@
INSERT INTO "TemplateEntity" VALUES('digital_detox','Digital Detox','Reclaim attention with phone-free blocks and evenings.',9,'Daily',NULL,0,0,0,'Detox',30,0,'Heavy phone users','');
-- @@
INSERT INTO "TemplateEntity" VALUES('personal_finance','Personal Finance','Small daily money checks that build financial control.',5,'Daily',NULL,0,0,0,'Finance',30,0,'Budgeting and saving','');
-- @@
INSERT INTO "TemplateEntity" VALUES('home_personal_organization','Home & Personal Organization','Keep your space and admin tidy with a few minutes a day.',7,'Daily',NULL,0,0,0,'Daily',30,0,'A calmer, organised home','');
-- @@
INSERT INTO "TemplateEntity" VALUES('personal_growth','Personal Growth','Reflection, learning and goals for steady self-improvement.',10,'Daily',NULL,0,0,0,'Growth',30,0,'Personal development','');
-- @@
INSERT INTO "TemplateEntity" VALUES('5_am_early_riser_routine','5 AM Early-Riser Routine','An early start with quiet time before the world wakes.',10,'Daily',NULL,0,0,0,'Morning',30,0,'Early risers','');
-- @@
INSERT INTO "TemplateEntity" VALUES('weekend_routine','Weekend Routine','A relaxed structure for Saturdays and Sundays.',15,'Weekends',NULL,0,0,0,'Daily',30,0,'Restful, productive weekends','');
-- @@
INSERT INTO "TemplateEntity" VALUES('21_day_discipline_challenge','21-Day Discipline Challenge','Three weeks of non-negotiables to build self-discipline.',14,'21 days',NULL,0,0,0,'Challenge',21,0,'A focused reset','');
-- @@
INSERT INTO "TemplateEntity" VALUES('30_day_personal_growth_challenge','30-Day Personal Growth Challenge','A month-long program across body, mind and skills.',12,'30 days',NULL,0,0,0,'Challenge',30,0,'Committed self-improvement','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_master_daily','15-Arc Master Daily Routine','Complete self-improvement system covering all 15 life arcs: Winter, Gym, Study, Career, Money, Monk, Spiritual, Health, Knowledge, Discipline, Glow-Up, Reset, Build, Peace, Transformation.',23,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_winter','Winter Arc — Discipline & Consistency','Build iron discipline and consistency. 5:30 AM wake up, workout daily, complete Top 3 priorities, study, sleep by 10:30 PM. Never miss twice.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_gym','Gym Arc — Strength & Fitness','Build strength, fitness and physical consistency. Structured weekly split: upper/lower/cardio. 20–30 min movement even on rest days.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_study','Study Arc — Focused Learning','Structured academic or technical learning. 45 min focused study + 10 min practice + 5 min review each session. Mon–Thu: new concepts. Fri: revision. Sat: practice. Sun: review.',10,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_career','Career Arc — Professional Growth','Accelerate professional capability. Deep work blocks, skill learning, architecture, performance, AI/ML, documentation. Choose one career skill as weekly focus.',11,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_money','Money Arc — Finance & Wealth','Control personal finances daily. Record expenses, track spending, review savings. Weekly: spending review + savings rate. Monthly: net-worth update, budget review.',6,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_monk','Monk Arc — Focus & No Distraction','Reduce distractions and reclaim attention. No social media at wake-up. No phone during deep work. Batch notifications. Digital shutdown after 10 PM.',8,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_spiritual','Spiritual Arc — Meditation & Reflection','Develop reflection, gratitude and inner discipline. Morning meditation/prayer/breathing. Evening quiet reflection. Choose your practice.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_health','Health Arc — Nutrition, Sleep & Recovery','Support energy, recovery and long-term health. Balanced meals, adequate protein, hydration, daily movement, consistent sleep, limit processed food.',10,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_knowledge','Knowledge Arc — Reading & Broad Learning','Become broadly knowledgeable. Read consistently in technology, science, business, history, philosophy. Focus on consistency over page counts.',6,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_discipline','Discipline Arc — Execution & Time Management','Execute what you plan. Morning: write Top 3 priorities. Night: review what you completed, what you avoided, what caused distraction.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_glowup','Glow-Up Arc — Grooming & Confidence','Improve presentation, grooming and confidence. Morning: shower, skincare, hair, clean clothes. Weekly: hair/beard maintenance, nail care, clothing organization.',11,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_reset','Reset Arc — Remove Bad Habits','Remove what''s holding you back and rebuild. Daily: identify one bad habit to reduce and one good habit to strengthen. Sunday: full weekly reset.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_build','Build Arc — Projects & Portfolio','Build something tangible every week. Android apps, open-source, portfolio, AI tools, automation, side projects. Build > consume. Aim for visible output weekly.',8,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_peace','Peace Arc — Mental Space & Calm','Protect mental space and reduce unnecessary stress. Quiet time daily, phone-free walks, meaningful time with family/friends, organized workspace.',9,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
INSERT INTO "TemplateEntity" VALUES('arc_transformation','Transformation Arc — Full Life System','Combine the strongest elements of all 15 arcs into a sustainable lifestyle. Transformation is not a separate routine — it is the result of executing the other arcs consistently.',19,'Daily',NULL,0,0,0,'Arc',30,0,'Building a steady routine','');
-- @@
CREATE TABLE TemplateHabitEntity (
    id TEXT NOT NULL PRIMARY KEY,
    templateId TEXT NOT NULL,
    name TEXT NOT NULL,
    startTime TEXT NOT NULL,
    durationMinutes INTEGER NOT NULL,
    trackingMode TEXT NOT NULL,
    target TEXT NOT NULL,
    repeatDays TEXT NOT NULL,
    reminderEnabled INTEGER NOT NULL DEFAULT 1,
    sortOrder INTEGER NOT NULL,
    category TEXT,
    icon TEXT,
    color TEXT,
    habitType TEXT NOT NULL DEFAULT 'BOOLEAN',
    targetValue REAL NOT NULL DEFAULT 1,
    unit TEXT,
    scheduleType TEXT NOT NULL DEFAULT 'DAILY',
    weeklyTarget INTEGER NOT NULL DEFAULT 0,
    intervalDays INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (templateId) REFERENCES TemplateEntity(id) ON DELETE CASCADE
);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_0','morning_discipline','Wake up','06:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_1','morning_discipline','Drink a glass of water','06:05',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_2','morning_discipline','Make your bed','06:10',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_3','morning_discipline','Meditation / breathing','06:15',10,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_4','morning_discipline','Light stretching / mobility','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('morning_discipline_habit_5','morning_discipline','Plan the day','06:45',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('deep_work_block_habit_0','deep_work_block','Phone away, clear workspace','08:45',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('deep_work_block_habit_1','deep_work_block','Deep work session','09:00',90,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('deep_work_block_habit_2','deep_work_block','Recovery break','10:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('deep_work_block_habit_3','deep_work_block','Second deep work session','10:45',75,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_0','30_day_challenge','Daily Review','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_1','30_day_challenge','Deep Work','09:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_2','30_day_challenge','Lunch Walk','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_3','30_day_challenge','Learning','15:00',60,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_4','30_day_challenge','Workout','18:00',60,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_5','30_day_challenge','Reading','20:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_6','30_day_challenge','Plan Tomorrow','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_challenge_habit_7','30_day_challenge','Sleep','22:30',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('6am_routine_habit_0','6am_routine','Wake up at 6 AM','06:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('6am_routine_habit_1','6am_routine','Hydrate','06:05',5,'MANUAL','2.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'COUNT',2.0,'glasses','DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('6am_routine_habit_2','6am_routine','Light exercise','06:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('6am_routine_habit_3','6am_routine','Cold shower','06:40',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('6am_routine_habit_4','6am_routine','Journal','06:55',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('evening_wind_down_habit_0','evening_wind_down','Digital sunset','21:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('evening_wind_down_habit_1','evening_wind_down','Tidy up your space','21:10',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('evening_wind_down_habit_2','evening_wind_down','Read fiction','21:30',20,'MANUAL','20.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'DURATION',20.0,'min','DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('evening_wind_down_habit_3','evening_wind_down','Gratitude journal','22:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_starter_pack_habit_0','fitness_starter_pack','20-minute workout','07:00',20,'TIMER','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_starter_pack_habit_1','fitness_starter_pack','Drink water','08:00',5,'MANUAL','8.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'COUNT',8.0,'glasses','DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_starter_pack_habit_2','fitness_starter_pack','Protein with every meal','13:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_starter_pack_habit_3','fitness_starter_pack','Walk 8,000 steps','18:00',60,'MANUAL','8000.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'VALUE',8000.0,'steps','DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_starter_pack_habit_4','fitness_starter_pack','Stretch before bed','21:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_0','balanced_daily_routine','Wake Up','05:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_1','balanced_daily_routine','Drink Water','05:35',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_2','balanced_daily_routine','Meditation / Breathing','05:40',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_3','balanced_daily_routine','Exercise / Jogging','05:50',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_4','balanced_daily_routine','Shower & Get Ready','06:20',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_5','balanced_daily_routine','Make Bed & Organize Room','07:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_6','balanced_daily_routine','Breakfast','07:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_7','balanced_daily_routine','Reading / Affirmations','07:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_8','balanced_daily_routine','Prepare for Work','07:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_9','balanced_daily_routine','Commute / Podcast','08:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_10','balanced_daily_routine','Water + Mindfulness Break','10:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_11','balanced_daily_routine','Healthy Lunch','12:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_12','balanced_daily_routine','Deep Work / Priority Task','13:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_13','balanced_daily_routine','Walking Break','15:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_14','balanced_daily_routine','Plan Tomorrow''s Priorities','17:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_15','balanced_daily_routine','Commute / Personal Errands','18:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,15,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_16','balanced_daily_routine','Dinner','19:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,16,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_17','balanced_daily_routine','Reading / Learning','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,17,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_18','balanced_daily_routine','Stretching','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,18,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_19','balanced_daily_routine','Digital Detox / Wind-down','21:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,19,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('balanced_daily_routine_habit_20','balanced_daily_routine','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,20,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_0','simple_daily_routine','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_1','simple_daily_routine','Drink Water','06:05',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_2','simple_daily_routine','Exercise','06:15',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_3','simple_daily_routine','Shower','06:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_4','simple_daily_routine','Breakfast','07:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_5','simple_daily_routine','Reading','07:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_6','simple_daily_routine','Start Work / Commute','08:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_7','simple_daily_routine','Drink Water','10:30',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_8','simple_daily_routine','Lunch','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_9','simple_daily_routine','15-Minute Walk','15:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_10','simple_daily_routine','Finish Work','18:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_11','simple_daily_routine','Dinner','19:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_12','simple_daily_routine','Personal Learning','20:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_13','simple_daily_routine','Stretching','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_14','simple_daily_routine','No Phone / Wind-down','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('simple_daily_routine_habit_15','simple_daily_routine','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,15,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_0','30_minute_morning_routine','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_1','30_minute_morning_routine','Drink Water','06:05',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_2','30_minute_morning_routine','Quick Exercise','06:10',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_3','30_minute_morning_routine','Stretching','06:20',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_4','30_minute_morning_routine','Plan the Day','06:25',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_minute_morning_routine_habit_5','30_minute_morning_routine','Start Day','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_0','productive_morning_routine','Wake Up','05:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_1','productive_morning_routine','Drink Water','05:35',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_2','productive_morning_routine','Meditation','05:40',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_3','productive_morning_routine','Exercise','05:50',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_4','productive_morning_routine','Shower','06:20',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_5','productive_morning_routine','Journal','06:40',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_6','productive_morning_routine','Read','06:50',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_7','productive_morning_routine','Breakfast','07:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_8','productive_morning_routine','Plan Top 3 Priorities','07:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('productive_morning_routine_habit_9','productive_morning_routine','Deep Work','08:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_0','night_routine','Finish Dinner','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_1','night_routine','Prepare for Tomorrow','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_2','night_routine','Clean / Organize Room','21:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_3','night_routine','Digital Detox','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_4','night_routine','Reading','21:40',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_5','night_routine','Meditation / Breathing','21:55',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('night_routine_habit_6','night_routine','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_0','fitness_routine','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_1','fitness_routine','Drink Water','06:05',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_2','fitness_routine','Warm-up','06:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_3','fitness_routine','Cardio','06:25',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_4','fitness_routine','Strength Training','06:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_5','fitness_routine','Stretching','07:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_6','fitness_routine','Shower','07:20',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_7','fitness_routine','Healthy Breakfast','07:40',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_8','fitness_routine','Healthy Lunch','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_9','fitness_routine','Protein / Healthy Snack','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_10','fitness_routine','Light Dinner','19:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_11','fitness_routine','Recovery Stretch','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('fitness_routine_habit_12','fitness_routine','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_0','healthy_lifestyle','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_1','healthy_lifestyle','Drink Water','06:05',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_2','healthy_lifestyle','Morning Walk','06:15',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_3','healthy_lifestyle','Stretching','06:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_4','healthy_lifestyle','Healthy Breakfast','07:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_5','healthy_lifestyle','Water Break','10:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_6','healthy_lifestyle','Balanced Lunch','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_7','healthy_lifestyle','Fruit / Healthy Snack','15:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_8','healthy_lifestyle','Short Walk','17:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_9','healthy_lifestyle','Light Dinner','19:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_10','healthy_lifestyle','Wind-down','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('healthy_lifestyle_habit_11','healthy_lifestyle','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_0','mindfulness_mental_wellness','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_1','mindfulness_mental_wellness','Deep Breathing','06:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_2','mindfulness_mental_wellness','Meditation','06:20',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_3','mindfulness_mental_wellness','Gratitude Journal','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_4','mindfulness_mental_wellness','Morning Walk','07:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_5','mindfulness_mental_wellness','Mindfulness Break','10:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_6','mindfulness_mental_wellness','Lunch Without Phone','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_7','mindfulness_mental_wellness','Breathing Break','15:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_8','mindfulness_mental_wellness','Outdoor Walk','18:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_9','mindfulness_mental_wellness','Reflection','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_10','mindfulness_mental_wellness','Digital Detox','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('mindfulness_mental_wellness_habit_11','mindfulness_mental_wellness','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_0','student_study_routine','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_1','student_study_routine','Exercise','06:15',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_2','student_study_routine','Shower','06:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_3','student_study_routine','Breakfast','07:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_4','student_study_routine','Review Yesterday''s Topics','07:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_5','student_study_routine','Study Session 1','09:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_6','student_study_routine','Break','11:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_7','student_study_routine','Study Session 2','11:15',60,'TIMER','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_8','student_study_routine','Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_9','student_study_routine','Study Session 3','14:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_10','student_study_routine','Break / Walk','16:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_11','student_study_routine','Practice / Assignments','17:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_12','student_study_routine','Dinner','19:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_13','student_study_routine','Revision','20:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_14','student_study_routine','Plan Tomorrow','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('student_study_routine_habit_15','student_study_routine','Sleep','22:30',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,15,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_0','work_productivity_routine','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_1','work_productivity_routine','Exercise','06:15',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_2','work_productivity_routine','Breakfast','07:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_3','work_productivity_routine','Plan Work Priorities','07:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_4','work_productivity_routine','Deep Work','09:00',60,'TIMER','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_5','work_productivity_routine','Email / Communication','11:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_6','work_productivity_routine','Deep Work','11:30',60,'TIMER','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_7','work_productivity_routine','Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_8','work_productivity_routine','Important Tasks','14:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_9','work_productivity_routine','Break / Walk','16:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_10','work_productivity_routine','Meetings / Collaboration','16:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_11','work_productivity_routine','Review Progress','17:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_12','work_productivity_routine','Plan Tomorrow','18:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('work_productivity_routine_habit_13','work_productivity_routine','Finish Work','19:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_0','reading_learning','Read 10 Minutes','06:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_1','reading_learning','Learning / Course','07:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_2','reading_learning','Read During Lunch','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_3','reading_learning','Learning Session','17:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_4','reading_learning','Read 20 Minutes','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('reading_learning_habit_5','reading_learning','Write Key Learnings','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_0','digital_detox','No Phone for 30 Minutes','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_1','digital_detox','Phone-Free Breakfast','07:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_2','digital_detox','10-Minute Screen Break','10:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_3','digital_detox','Phone-Free Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_4','digital_detox','Screen Break','15:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_5','digital_detox','No Social Media','19:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_6','digital_detox','Digital Detox','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_7','digital_detox','Reading','21:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('digital_detox_habit_8','digital_detox','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_finance_habit_0','personal_finance','Check Today''s Budget','08:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_finance_habit_1','personal_finance','Record Expenses','13:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_finance_habit_2','personal_finance','Review Spending','18:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_finance_habit_3','personal_finance','Update Expense Tracker','20:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_finance_habit_4','personal_finance','Review Savings Goal','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_0','home_personal_organization','Make Bed','06:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_1','home_personal_organization','Organize Room','06:40',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_2','home_personal_organization','Prepare Clothes','07:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_3','home_personal_organization','Clean Workspace','19:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_4','home_personal_organization','Organize Personal Items','20:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_5','home_personal_organization','Prepare Tomorrow''s Items','20:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('home_personal_organization_habit_6','home_personal_organization','10-Minute Home Reset','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_0','personal_growth','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_1','personal_growth','Meditation','06:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_2','personal_growth','Exercise','06:20',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_3','personal_growth','Read','07:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_4','personal_growth','Daily Affirmations','07:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_5','personal_growth','Skill Development','13:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_6','personal_growth','Learn Something New','18:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_7','personal_growth','Personal Reflection','20:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_8','personal_growth','Journal','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('personal_growth_habit_9','personal_growth','Plan Tomorrow','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_0','5_am_early_riser_routine','Wake Up','05:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_1','5_am_early_riser_routine','Drink Water','05:05',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_2','5_am_early_riser_routine','Meditation','05:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_3','5_am_early_riser_routine','Exercise','05:20',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_4','5_am_early_riser_routine','Shower','05:50',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_5','5_am_early_riser_routine','Reading','06:10',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_6','5_am_early_riser_routine','Journal','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_7','5_am_early_riser_routine','Plan Day','06:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_8','5_am_early_riser_routine','Breakfast','07:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('5_am_early_riser_routine_habit_9','5_am_early_riser_routine','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_0','weekend_routine','Wake Up','07:00',15,'MANUAL','1.0','6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_1','weekend_routine','Drink Water','07:05',5,'PASSIVE','1.0','6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_2','weekend_routine','Make Bed','07:15',5,'MANUAL','1.0','6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_3','weekend_routine','Outdoor Walk','07:20',30,'MANUAL','1.0','6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_4','weekend_routine','Breakfast','07:45',15,'MANUAL','1.0','6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_5','weekend_routine','Reading','08:15',30,'MANUAL','1.0','6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_6','weekend_routine','Personal Project','09:00',15,'MANUAL','1.0','6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_7','weekend_routine','Household Tasks','11:00',15,'MANUAL','1.0','6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_8','weekend_routine','Lunch','13:00',30,'MANUAL','1.0','6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_9','weekend_routine','Hobby / Learning','15:00',15,'MANUAL','1.0','6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_10','weekend_routine','Outdoor Activity','17:00',15,'MANUAL','1.0','6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_11','weekend_routine','Dinner','19:30',30,'MANUAL','1.0','6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_12','weekend_routine','Relax / Entertainment','20:30',15,'MANUAL','1.0','6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_13','weekend_routine','Stretch + Wind-down','21:30',15,'MANUAL','1.0','6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('weekend_routine_habit_14','weekend_routine','Sleep','22:30',480,'MANUAL','1.0','6,7',1,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_0','21_day_discipline_challenge','Wake Up','05:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_1','21_day_discipline_challenge','Make Bed','05:35',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_2','21_day_discipline_challenge','Drink Water','05:40',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_3','21_day_discipline_challenge','Exercise','05:45',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_4','21_day_discipline_challenge','Meditation','06:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_5','21_day_discipline_challenge','Cold / Normal Shower','06:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_6','21_day_discipline_challenge','Healthy Breakfast','07:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_7','21_day_discipline_challenge','Plan Top 3 Tasks','08:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_8','21_day_discipline_challenge','Healthy Lunch','12:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_9','21_day_discipline_challenge','Walk','15:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_10','21_day_discipline_challenge','Reading','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_11','21_day_discipline_challenge','Journal','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_12','21_day_discipline_challenge','No Phone','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('21_day_discipline_challenge_habit_13','21_day_discipline_challenge','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_0','30_day_personal_growth_challenge','Wake Up','06:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_1','30_day_personal_growth_challenge','Meditation','06:10',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_2','30_day_personal_growth_challenge','Exercise','06:20',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_3','30_day_personal_growth_challenge','Reading','06:50',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_4','30_day_personal_growth_challenge','Affirmations','07:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_5','30_day_personal_growth_challenge','Plan Goals','07:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_6','30_day_personal_growth_challenge','Skill Learning','13:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_7','30_day_personal_growth_challenge','Practice Skill','18:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_8','30_day_personal_growth_challenge','Reflection','20:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_9','30_day_personal_growth_challenge','Journal','20:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_10','30_day_personal_growth_challenge','Tomorrow Planning','21:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('30_day_personal_growth_challenge_habit_11','30_day_personal_growth_challenge','Sleep','22:00',480,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_0','arc_master_daily','Wake Up + Make Bed + Drink Water','05:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_1','arc_master_daily','Meditation / Prayer / Breathing','05:40',20,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_2','arc_master_daily','Workout / Running / Mobility','06:00',45,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_3','arc_master_daily','Shower + Grooming','06:45',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_4','arc_master_daily','Breakfast','07:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_5','arc_master_daily','Daily Planning + Top 3 Priorities','07:35',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_6','arc_master_daily','Deep Study / Technical Learning','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_7','arc_master_daily','Prepare for Work','08:50',25,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_8','arc_master_daily','Travel / Commute (Knowledge/No Scroll)','09:15',45,'MANUAL','1.0','1,2,3,4,5,6,7',0,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_9','arc_master_daily','Deep Professional Work','10:00',180,'TIMER','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_10','arc_master_daily','Lunch + Short Break','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_11','arc_master_daily','Focused Work','13:30',150,'TIMER','1.0','1,2,3,4,5,6,7',0,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_12','arc_master_daily','Break / Walk / Reset','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_13','arc_master_daily','Work + Project Execution','16:15',165,'TIMER','1.0','1,2,3,4,5,6,7',0,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_14','arc_master_daily','Travel / Decompression','19:00',60,'MANUAL','1.0','1,2,3,4,5,6,7',0,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_15','arc_master_daily','Dinner','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,15,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_16','arc_master_daily','Walk / Family / Personal Time','20:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,16,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_17','arc_master_daily','Side Project / Portfolio (Build Arc)','21:00',30,'TIMER','1.0','1,2,3,4,5,6,7',1,17,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_18','arc_master_daily','Money Check / Expense Tracking','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,18,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_19','arc_master_daily','Reading (Knowledge Arc)','21:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,19,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_20','arc_master_daily','Daily Review + Tomorrow Plan','22:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,20,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_21','arc_master_daily','No-Screen Wind-Down (Monk Arc)','22:15',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,21,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_master_daily_habit_22','arc_master_daily','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,22,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_0','arc_winter','Wake Up 5:30 AM','05:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_1','arc_winter','Make Bed Immediately','05:32',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_2','arc_winter','Drink Water','05:37',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_3','arc_winter','Workout (Never Skip)','06:00',45,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_4','arc_winter','Top 3 Priorities Planning','07:35',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_5','arc_winter','Deep Learning Session','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_6','arc_winter','Complete Top 3 Priorities','10:00',180,'TIMER','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_7','arc_winter','Daily Review — What Did I Execute?','22:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_winter_habit_8','arc_winter','Sleep by 10:30 PM','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_0','arc_gym','Wake Up + Drink Water','06:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_1','arc_gym','Workout (Upper/Lower/Cardio per Day)','06:00',45,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_2','arc_gym','Stretch / Mobility 5–10 Min','06:45',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_3','arc_gym','Shower + Grooming','06:55',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_4','arc_gym','Protein / Healthy Breakfast','07:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_5','arc_gym','Healthy Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_6','arc_gym','Break / Short Walk','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_7','arc_gym','Protein / Healthy Dinner','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_gym_habit_8','arc_gym','Sleep (Recovery)','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_0','arc_study','Wake Up + Morning Routine','06:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_1','arc_study','Breakfast','07:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_2','arc_study','Review Yesterday''s Topics (5 min)','07:45',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_3','arc_study','Deep Study — 45 Min Focused','07:50',45,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_4','arc_study','Practice / Apply Concepts (10 min)','08:35',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_5','arc_study','Notes & Review (5 min)','08:45',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_6','arc_study','Study Session 2 (Afternoon)','13:30',60,'TIMER','1.0','1,2,3,4,5,6,7',0,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_7','arc_study','Evening Study / Revision','20:00',45,'TIMER','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_8','arc_study','Write Key Learnings','21:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_study_habit_9','arc_study','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_0','arc_career','Wake Up + Morning Routine','06:00',75,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_1','arc_career','Career Skill Study (Technical)','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_2','arc_career','Deep Professional Work — Block 1','09:00',120,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_3','arc_career','Email / Communication (Batch)','11:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_4','arc_career','Deep Professional Work — Block 2','11:30',90,'TIMER','1.0','1,2,3,4,5,6,7',0,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_5','arc_career','Lunch Break','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_6','arc_career','Important Tasks / Meetings','14:00',120,'TIMER','1.0','1,2,3,4,5,6,7',0,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_7','arc_career','Break / Walk','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_8','arc_career','Work + Project','16:15',165,'TIMER','1.0','1,2,3,4,5,6,7',0,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_9','arc_career','Review Progress + Plan Tomorrow','17:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_career_habit_10','arc_career','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_0','arc_money','Check Today''s Budget (Morning)','08:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_1','arc_money','Record Lunch Expenses','13:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',0,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_2','arc_money','Check Unnecessary Spending','18:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_3','arc_money','Money Check / Record All Expenses','21:30',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_4','arc_money','Review Savings Goal','21:45',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_money_habit_5','arc_money','Review Upcoming Payments','21:55',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_0','arc_monk','Wake Up — No Phone for 30 Min','05:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_1','arc_monk','Morning Routine (Phone Free)','06:00',75,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_2','arc_monk','Deep Work Block — Phone Away','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_3','arc_monk','Phone-Free Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_4','arc_monk','Screen Break — Eyes Rest','15:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_5','arc_monk','No Social Media After 7 PM','19:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_6','arc_monk','Digital Shutdown — No Screens','22:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_monk_habit_7','arc_monk','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_0','arc_spiritual','Wake Up + Drink Water','05:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_1','arc_spiritual','Meditation / Prayer / Breathing','05:40',20,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_2','arc_spiritual','Gratitude Journal (3 Things)','06:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_3','arc_spiritual','Morning Walk (Mindful)','06:10',20,'MANUAL','1.0','1,2,3,4,5,6,7',0,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_4','arc_spiritual','Mindfulness Break (Mid-Day)','13:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',0,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_5','arc_spiritual','Breathing Break (Afternoon)','15:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_6','arc_spiritual','Walk Without Phone','20:30',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_7','arc_spiritual','Quiet Reflection / Prayer','22:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_spiritual_habit_8','arc_spiritual','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_0','arc_health','Wake Up + Drink Water (500ml)','05:30',5,'PASSIVE','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_1','arc_health','Morning Movement / Workout','06:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_2','arc_health','Healthy Balanced Breakfast','07:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_3','arc_health','Hydration Check (Mid-Morning)','10:00',5,'PASSIVE','1.0','1,2,3,4,5,6,7',0,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_4','arc_health','Balanced Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_5','arc_health','Walk / Movement Break','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_6','arc_health','Healthy Dinner','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_7','arc_health','Walk After Dinner','20:30',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_8','arc_health','Recovery Stretch','22:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_health_habit_9','arc_health','Sleep 7–8 Hours','22:30',450,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_0','arc_knowledge','Morning Read (10 min)','06:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_1','arc_knowledge','Commute Learning (Podcast/Article)','09:15',45,'MANUAL','1.0','1,2,3,4,5,6,7',0,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_2','arc_knowledge','Lunch Break Reading (10 min)','13:15',10,'MANUAL','1.0','1,2,3,4,5,6,7',0,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_3','arc_knowledge','Evening Learning Session','20:30',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_4','arc_knowledge','Night Reading (Tech/Science/Business)','21:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_knowledge_habit_5','arc_knowledge','Note Key Insight of the Day','22:05',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_0','arc_discipline','Wake Up on Schedule','05:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_1','arc_discipline','Write Top 3 Priorities','07:35',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_2','arc_discipline','Time-Block Deep Work','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_3','arc_discipline','Execute Priority #1','10:00',90,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_4','arc_discipline','Execute Priority #2','13:30',90,'TIMER','1.0','1,2,3,4,5,6,7',0,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_5','arc_discipline','Execute Priority #3','15:30',60,'TIMER','1.0','1,2,3,4,5,6,7',0,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_6','arc_discipline','Daily Review (What Did I Complete?)','22:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_7','arc_discipline','Plan Tomorrow','22:10',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_discipline_habit_8','arc_discipline','Sleep on Time','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_0','arc_glowup','Wake Up + Drink Water','06:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_1','arc_glowup','Workout / Exercise','06:05',45,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_2','arc_glowup','Shower','06:50',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_3','arc_glowup','Skincare Routine','07:05',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_4','arc_glowup','Hair + Grooming','07:10',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_5','arc_glowup','Wear Clean / Planned Outfit','07:15',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_6','arc_glowup','Healthy Breakfast','07:20',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_7','arc_glowup','Posture Check (Mid-Day)','12:00',2,'MANUAL','1.0','1,2,3,4,5,6,7',0,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_8','arc_glowup','Evening Walk (Confidence + Fitness)','20:30',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_9','arc_glowup','Night Skincare','22:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_glowup_habit_10','arc_glowup','Sleep (Beauty Recovery)','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_0','arc_reset','Wake Up + No Phone','06:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_1','arc_reset','Morning Routine (Clean Start)','06:10',60,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_2','arc_reset','Identify Today''s Bad Habit to Reduce','07:35',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_3','arc_reset','Identify Good Habit to Strengthen','07:40',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_4','arc_reset','Avoid Identified Trigger (Track)','09:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',0,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_5','arc_reset','Workspace / Room Tidy','20:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_6','arc_reset','Daily Reset Review','22:00',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_7','arc_reset','Plan One Fix for Tomorrow','22:10',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_reset_habit_8','arc_reset','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_0','arc_build','Wake Up + Morning Routine','06:00',90,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_1','arc_build','Technical Learning (Career/Build)','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_2','arc_build','Deep Work Block (Professional)','09:00',240,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_3','arc_build','Lunch Break','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_4','arc_build','Build Block — Project / Code','21:00',30,'TIMER','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_5','arc_build','Commit / Document Progress','21:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_6','arc_build','Review Build Output of the Week (Sun)','21:45',15,'MANUAL','1.0','6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_build_habit_7','arc_build','Sleep','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_0','arc_peace','Wake Up — Slow Start (No Urgency)','06:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_1','arc_peace','Meditation / Breathing (5–10 min)','06:05',10,'TIMER','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_2','arc_peace','Organized Workspace Check','07:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_3','arc_peace','Phone-Free Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_4','arc_peace','Break / Walk Without Phone','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_5','arc_peace','Decompression After Work','19:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',0,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_6','arc_peace','Walk / Family / Personal Time','20:30',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_7','arc_peace','Quiet Evening (Low Stimulation)','22:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_peace_habit_8','arc_peace','Sleep (Protect Recovery)','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_0','arc_transformation','Wake Up on Schedule','05:30',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,0,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_1','arc_transformation','No Phone — Make Bed + Water','05:32',8,'MANUAL','1.0','1,2,3,4,5,6,7',1,1,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_2','arc_transformation','Meditation / Breathing','05:40',20,'TIMER','1.0','1,2,3,4,5,6,7',1,2,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_3','arc_transformation','Workout (Never Skip)','06:00',45,'TIMER','1.0','1,2,3,4,5,6,7',1,3,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_4','arc_transformation','Shower + Grooming','06:45',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,4,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_5','arc_transformation','Healthy Breakfast','07:15',20,'MANUAL','1.0','1,2,3,4,5,6,7',1,5,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_6','arc_transformation','Top 3 Priorities + Daily Plan','07:35',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,6,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_7','arc_transformation','Deep Learning Session','07:50',60,'TIMER','1.0','1,2,3,4,5,6,7',1,7,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_8','arc_transformation','Professional Deep Work','09:00',240,'TIMER','1.0','1,2,3,4,5,6,7',1,8,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_9','arc_transformation','Healthy Lunch','13:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,9,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_10','arc_transformation','Deep Work / Career Priorities','13:30',150,'TIMER','1.0','1,2,3,4,5,6,7',0,10,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_11','arc_transformation','Movement Break','16:00',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,11,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_12','arc_transformation','Eat Reasonably Well (Dinner)','20:00',30,'MANUAL','1.0','1,2,3,4,5,6,7',1,12,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_13','arc_transformation','Build — Side Project / Portfolio','21:00',30,'TIMER','1.0','1,2,3,4,5,6,7',1,13,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_14','arc_transformation','Track Money','21:30',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,14,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_15','arc_transformation','Read (Knowledge Arc)','21:45',15,'MANUAL','1.0','1,2,3,4,5,6,7',1,15,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_16','arc_transformation','Limit Distractions Check','22:00',5,'MANUAL','1.0','1,2,3,4,5,6,7',1,16,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_17','arc_transformation','Reflect + Tomorrow Plan','22:05',10,'MANUAL','1.0','1,2,3,4,5,6,7',1,17,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
INSERT INTO "TemplateHabitEntity" VALUES('arc_transformation_habit_18','arc_transformation','Sleep on Time','22:30',420,'MANUAL','1.0','1,2,3,4,5,6,7',1,18,NULL,NULL,NULL,'BOOLEAN',1.0,NULL,'DAILY',0,1);
-- @@
CREATE TABLE UserSessionEntity (
    userId TEXT NOT NULL PRIMARY KEY,
    email TEXT NOT NULL,
    displayName TEXT NOT NULL,
    isGuest INTEGER NOT NULL DEFAULT 0,
    activePathId TEXT,
    createdAt TEXT NOT NULL
);
-- @@
INSERT INTO "UserSessionEntity" VALUES('local_user','asha@example.com','Asha',0,NULL,'2026-12-01T09:00:00');
-- @@
CREATE TABLE UserTemplateEntity (
    id TEXT NOT NULL PRIMARY KEY,
    userId TEXT NOT NULL,
    templateId TEXT NOT NULL,
    currentDay INTEGER NOT NULL DEFAULT 1,
    totalDays INTEGER NOT NULL DEFAULT 30,
    progressPercent INTEGER NOT NULL DEFAULT 0,
    isActive INTEGER NOT NULL DEFAULT 1,
    name TEXT,
    startDate TEXT,
    status TEXT NOT NULL DEFAULT 'ACTIVE',
    endedAt TEXT,
    FOREIGN KEY (templateId) REFERENCES TemplateEntity(id) ON DELETE CASCADE
);
-- @@
INSERT INTO "UserTemplateEntity" VALUES('trk_095ae183-f06f-4175-ada2-f3959b0b84f7','local_user','morning_discipline',1,30,0,1,'Morning Discipline','2026-12-01','ACTIVE',NULL);
-- @@
CREATE INDEX idx_action_date ON ActionRecordEntity(date);
-- @@
CREATE INDEX idx_action_practice ON ActionRecordEntity(practiceId);
-- @@
CREATE INDEX idx_practice_active ON PracticeEntity(isActive);
-- @@
CREATE INDEX idx_principle_path ON PrincipleEntity(lifePathId);
-- @@
CREATE INDEX idx_evidence_record ON EvidenceEntity(actionRecordId);
-- @@
CREATE INDEX idx_template_community ON TemplateEntity(isCommunity);
-- @@
CREATE INDEX idx_template_habit_tid ON TemplateHabitEntity(templateId);
-- @@
CREATE INDEX idx_user_template_user ON UserTemplateEntity(userId);
-- @@
CREATE UNIQUE INDEX idx_action_practice_date ON ActionRecordEntity(practiceId, date);
-- @@
CREATE INDEX idx_action_status ON ActionRecordEntity(status);
-- @@
CREATE INDEX idx_practice_tracker ON PracticeEntity(trackerId);
-- @@
CREATE UNIQUE INDEX idx_reflection_period ON ReflectionEntity(periodType, periodStart);
