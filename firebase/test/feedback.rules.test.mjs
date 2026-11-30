// Firestore rules tests for the feedback collection. Run with `npm test` (starts the emulator).
import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, test } from 'node:test';
import { assertFails, assertSucceeds, initializeTestEnvironment } from '@firebase/rules-unit-testing';
import {
  addDoc,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
} from 'firebase/firestore';

let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-vajrax',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});

after(async () => {
  await env.cleanup();
});

beforeEach(async () => {
  await env.clearFirestore();
});

const anon = () => env.unauthenticatedContext().firestore();

/** Exactly what MainActivity.submitFeedback sends. */
function feedback(overrides = {}) {
  return {
    email: 'user@example.com',
    description: 'The morning reminder did not ring today.',
    appVersion: '1.0',
    platform: 'android',
    deviceModel: 'Google Pixel 8',
    createdAt: serverTimestamp(),
    ...overrides,
  };
}

function without(field) {
  const data = feedback();
  delete data[field];
  return data;
}

async function seedFeedback() {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'feedback/seed'), feedback({ createdAt: Timestamp.now() }));
  });
}

describe('feedback create', () => {
  test('accepts the payload the app sends', async () => {
    await assertSucceeds(addDoc(collection(anon(), 'feedback'), feedback()));
  });

  test('accepts the longest message the app allows (1000 chars, non-Latin and emoji)', async () => {
    await assertSucceeds(addDoc(collection(anon(), 'feedback'), feedback({ description: 'क'.repeat(1000) })));
    // The app counts UTF-16 units, so an emoji uses 2 of its 1000.
    await assertSucceeds(addDoc(collection(anon(), 'feedback'), feedback({ description: '😀'.repeat(500) })));
  });

  test('accepts a 120-char email and the shortest message (10 chars)', async () => {
    const email = `${'a'.repeat(108)}@example.com`;
    await assertSucceeds(addDoc(collection(anon(), 'feedback'), feedback({ email, description: 'x'.repeat(10) })));
  });

  test('rejects a missing field', async () => {
    for (const field of ['email', 'description', 'appVersion', 'platform', 'deviceModel', 'createdAt']) {
      await assertFails(addDoc(collection(anon(), 'feedback'), without(field)));
    }
  });

  test('rejects an extra field', async () => {
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ isAdmin: true })));
  });

  test('rejects a bad email', async () => {
    for (const email of ['', 'not-an-email', 'a@b', 'a b@example.com', `${'a'.repeat(109)}@example.com`, 42]) {
      await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ email })));
    }
  });

  test('rejects a message that is too short, too long or not text', async () => {
    for (const description of ['x'.repeat(9), 'x'.repeat(1001), 1234567890]) {
      await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ description })));
    }
  });

  test('rejects bad app version, platform or device model', async () => {
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ appVersion: '' })));
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ appVersion: 'v'.repeat(33) })));
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ platform: 'ios' })));
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ deviceModel: 'd'.repeat(201) })));
  });

  test('rejects a client-made timestamp', async () => {
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ createdAt: Timestamp.now() })));
    await assertFails(addDoc(collection(anon(), 'feedback'), feedback({ createdAt: '2026-11-30' })));
  });
});

describe('feedback stays private', () => {
  test('no one can read one feedback or list them', async () => {
    await seedFeedback();
    await assertFails(getDoc(doc(anon(), 'feedback/seed')));
    await assertFails(getDocs(collection(anon(), 'feedback')));
    const signedIn = env.authenticatedContext('someone').firestore();
    await assertFails(getDoc(doc(signedIn, 'feedback/seed')));
    await assertFails(getDocs(collection(signedIn, 'feedback')));
  });

  test('no one can change, overwrite or delete feedback', async () => {
    await seedFeedback();
    await assertFails(updateDoc(doc(anon(), 'feedback/seed'), { description: 'changed by someone else' }));
    await assertFails(setDoc(doc(anon(), 'feedback/seed'), feedback()));
    await assertFails(deleteDoc(doc(anon(), 'feedback/seed')));
  });
});

describe('everything else is closed', () => {
  test('other collections cannot be read or written', async () => {
    await assertFails(setDoc(doc(anon(), 'users/u1'), { name: 'x' }));
    await assertFails(getDoc(doc(anon(), 'users/u1')));
    await assertFails(addDoc(collection(anon(), 'feedback/seed/replies'), { text: 'hi' }));
  });
});
