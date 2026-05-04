import { Injectable } from '@angular/core';

/**
 * Thin wrapper around localStorage with JSON helpers.
 * Replaces the AngularJS StorageService factory.
 */
@Injectable({ providedIn: 'root' })
export class StorageService {
  get(key: string): string | null {
    try {
      return localStorage.getItem(key);
    } catch {
      return null;
    }
  }

  getObject<T>(key: string): T | null {
    try {
      const raw = localStorage.getItem(key);
      return raw ? (JSON.parse(raw) as T) : null;
    } catch {
      return null;
    }
  }

  set(key: string, value: unknown): void {
    try {
      const payload = typeof value === 'object' ? JSON.stringify(value) : String(value);
      localStorage.setItem(key, payload);
    } catch {
      // Quota / privacy mode — swallow.
    }
  }

  remove(key: string): void {
    localStorage.removeItem(key);
  }
}
