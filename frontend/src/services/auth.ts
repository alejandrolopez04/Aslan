import { postJson, setAuthToken, type ApiError } from "./http";
import { readShared, writeShared } from "./localStore";

export type User = {
  id: string;
  name: string;
  email: string;
};

export type AuthErrorCode =
  | "EMAIL_IN_USE"
  | "INVALID_CREDENTIALS"
  | "LOCKED"
  | "CURRENT_PASSWORD_INVALID"
  | "INVALID_DATA"
  | "SERVER_ERROR";

export type AuthResult<T> =
  | { ok: true; data: T }
  | {
      ok: false;
      code: AuthErrorCode;
      message?: string;
      attemptsRemaining?: number;
      lockedUntil?: number;
    };

type AccountSummary = { id: string; nombre: string; correo: string };
type StartedSession = { token: string; expiracion: string };
type TokenClaims = { sub: string; nombre: string; correo: string };

const ERROR_CODES: Record<string, AuthErrorCode> = {
  CORREO_EN_USO: "EMAIL_IN_USE",
  CONTRASENA_INSEGURA: "INVALID_DATA",
  DATOS_INVALIDOS: "INVALID_DATA",
  CREDENCIALES_INVALIDAS: "INVALID_CREDENTIALS",
  CUENTA_BLOQUEADA: "LOCKED",
};

export type ProfileChanges = {
  name: string;
  email: string;
  currentPassword: string;
  newPassword?: string;
};

export interface AuthGateway {
  register(name: string, email: string, password: string): Promise<AuthResult<User>>;
  login(email: string, password: string): Promise<AuthResult<User>>;
  updateProfile(userId: string, changes: ProfileChanges): Promise<AuthResult<User>>;
  logout(): Promise<void>;
}

// HU04 aún no tiene endpoint. El perfil editado se guarda en el navegador (la contraseña
// nueva solo como hash SHA-256) y se aplica al iniciar sesión.
type StoredProfile = { name: string; email: string; passwordHash?: string };
type ActiveProfile = User & { password?: string; passwordHash?: string };

const KNOWN_ACCOUNTS_KEY = "cuentas-conocidas";
const profiles = new Map<string, ActiveProfile>();

function profileKey(userId: string) {
  return `perfil:${userId}`;
}

function knownAccounts() {
  return readShared<Record<string, string>>(KNOWN_ACCOUNTS_KEY, {});
}

function rememberAccount(email: string, userId: string) {
  writeShared(KNOWN_ACCOUNTS_KEY, { ...knownAccounts(), [normalizeEmail(email)]: userId });
}

async function sha256(value: string) {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return Array.from(new Uint8Array(digest), (byte) => byte.toString(16).padStart(2, "0")).join("");
}

async function matchesCurrentPassword(profile: ActiveProfile, candidate: string) {
  if (profile.passwordHash) return profile.passwordHash === (await sha256(candidate));
  return profile.password === candidate;
}

function passwordPolicyError(password: string) {
  if (password.length < 8 || !/[A-Za-zÁÉÍÓÚáéíóúÑñ]/.test(password) || !/\d/.test(password)) {
    return "La nueva contraseña debe tener mínimo 8 caracteres, al menos una letra y un número.";
  }
  return null;
}

function normalizeEmail(email: string) {
  return email.trim().toLowerCase();
}

function toUser(account: AccountSummary): User {
  return { id: account.id, name: account.nombre, email: account.correo };
}

function decodeClaims(token: string): TokenClaims {
  const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
  const json = new TextDecoder().decode(Uint8Array.from(atob(payload), (c) => c.charCodeAt(0)));
  return JSON.parse(json) as TokenClaims;
}

function failure(error: ApiError): AuthResult<never> {
  const lockedUntil = error.detalles?.bloqueadaHasta;
  return {
    ok: false,
    code: ERROR_CODES[error.codigo] ?? "SERVER_ERROR",
    message: error.mensaje,
    lockedUntil: lockedUntil ? Date.parse(String(lockedUntil)) : undefined,
  };
}

function publicUser(user: ActiveProfile): User {
  return { id: user.id, name: user.name, email: user.email };
}

export const authGateway: AuthGateway = {
  async register(name, email, password) {
    const result = await postJson<AccountSummary>("/api/auth/registro", {
      nombre: name,
      correo: email,
      contrasena: password,
    });
    if (!result.ok) return failure(result.error);
    rememberAccount(result.data.correo, result.data.id);
    return { ok: true, data: toUser(result.data) };
  },

  async login(email, password) {
    const result = await postJson<StartedSession>("/api/auth/login", {
      correo: email,
      contrasena: password,
    });
    if (!result.ok) return failure(result.error);

    setAuthToken(result.data.token);
    const claims = decodeClaims(result.data.token);
    const account = toUser({ id: claims.sub, nombre: claims.nombre, correo: claims.correo });
    rememberAccount(account.email, account.id);
    const saved = readShared<StoredProfile | null>(profileKey(account.id), null);
    const profile: ActiveProfile = saved ? { ...account, ...saved, password } : { ...account, password };
    profiles.set(account.id, profile);
    return { ok: true, data: publicUser(profile) };
  },

  async updateProfile(userId, changes) {
    const user = profiles.get(userId);
    if (!user) {
      return { ok: false, code: "INVALID_CREDENTIALS" };
    }

    const name = changes.name.trim();
    const email = normalizeEmail(changes.email);
    if (!name) return { ok: false, code: "INVALID_DATA", message: "Ingresa tu nombre." };
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      return { ok: false, code: "INVALID_DATA", message: "Ingresa un correo electrónico válido." };
    }

    const emailChanged = email !== user.email;
    const passwordChanged = Boolean(changes.newPassword);

    if ((emailChanged || passwordChanged) && !(await matchesCurrentPassword(user, changes.currentPassword))) {
      return { ok: false, code: "CURRENT_PASSWORD_INVALID" };
    }

    const owner = knownAccounts()[email];
    if (emailChanged && owner && owner !== userId) {
      return { ok: false, code: "EMAIL_IN_USE" };
    }

    if (changes.newPassword) {
      const policyError = passwordPolicyError(changes.newPassword);
      if (policyError) return { ok: false, code: "INVALID_DATA", message: policyError };
      user.passwordHash = await sha256(changes.newPassword);
      user.password = undefined;
    }

    user.name = name;
    user.email = email;
    if (emailChanged) rememberAccount(email, userId);
    writeShared(profileKey(userId), { name, email, passwordHash: user.passwordHash } satisfies StoredProfile);
    return { ok: true, data: publicUser(user) };
  },

  async logout() {
    await postJson<void>("/api/auth/logout");
    setAuthToken(null);
  },
};
