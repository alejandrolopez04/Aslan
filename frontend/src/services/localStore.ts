// Persistencia en el navegador para las historias que aún no tienen endpoint.
// Cada clave queda separada por usuario para que dos cuentas en el mismo equipo no se mezclen.

const PREFIX = "aslan";
let owner: string | null = null;

export function setStorageOwner(userId: string | null) {
  owner = userId;
}

function scopedKey(key: string) {
  return owner ? `${PREFIX}:${owner}:${key}` : null;
}

function read<T>(fullKey: string | null, fallback: T): T {
  if (!fullKey) return fallback;
  try {
    const raw = window.localStorage.getItem(fullKey);
    return raw === null ? fallback : (JSON.parse(raw) as T);
  } catch {
    return fallback;
  }
}

function write(fullKey: string | null, value: unknown) {
  if (!fullKey) return;
  try {
    if (value === null || value === undefined) window.localStorage.removeItem(fullKey);
    else window.localStorage.setItem(fullKey, JSON.stringify(value));
  } catch {
    // Sin almacenamiento disponible (modo privado): los datos viven solo en memoria.
  }
}

export function readOwned<T>(key: string, fallback: T): T {
  return read(scopedKey(key), fallback);
}

export function writeOwned(key: string, value: unknown) {
  write(scopedKey(key), value);
}

export function readShared<T>(key: string, fallback: T): T {
  return read(`${PREFIX}:${key}`, fallback);
}

export function writeShared(key: string, value: unknown) {
  write(`${PREFIX}:${key}`, value);
}
