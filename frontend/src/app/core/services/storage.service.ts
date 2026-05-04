import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class StorageService {
  private readonly storage: Storage = window.localStorage;

  get(key: string): string | null {
    try {
      return this.storage.getItem(key);
    } catch (e) {
      console.warn('[StorageService] Error reading key:', key, e);
      return null;
    }
  }

  getObject<T>(key: string): T | null {
    try {
      const val = this.storage.getItem(key);
      return val ? (JSON.parse(val) as T) : null;
    } catch (e) {
      console.warn('[StorageService] Error parsing key:', key, e);
      return null;
    }
  }

  set(key: string, value: unknown): void {
    try {
      if (typeof value === 'object' && value !== null) {
        this.storage.setItem(key, JSON.stringify(value));
      } else {
        this.storage.setItem(key, String(value));
      }
    } catch (e) {
      console.error('[StorageService] Error setting key:', key, e);
    }
  }

  remove(key: string): void {
    this.storage.removeItem(key);
  }

  clearAll(): void {
    this.storage.clear();
  }
}
