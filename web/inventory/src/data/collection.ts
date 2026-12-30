import { computed, signal } from '@angular/core';

/** A list from the API that is kept in memory, so pages can show it while it is loaded again. */
export class Collection<T extends { id: string }> {
  readonly #fetch: () => Promise<T[]>;
  readonly #items = signal<T[] | undefined>(undefined);
  readonly #error = signal<unknown>(undefined);
  #loading: Promise<void> | undefined;
  #changes = 0;

  /** Empty until the list has been loaded once. */
  readonly items = computed(() => this.#items() ?? []);
  readonly isLoaded = computed(() => this.#items() !== undefined);
  /** Why the last attempt to load failed. The items can still be there from an earlier one. */
  readonly error = this.#error.asReadonly();

  constructor(fetch: () => Promise<T[]>) {
    this.#fetch = fetch;
  }

  /** Never fails: the result is in the signals. */
  load(): Promise<void> {
    this.#loading ??= this.#load().finally(() => (this.#loading = undefined));
    return this.#loading;
  }

  /** Replaces an item, or adds it as the newest one. */
  put(item: T): void {
    this.#changes++;
    this.#items.update((items) => {
      if (!items) return items;
      return items.some(({ id }) => id === item.id)
        ? items.map((existing) => (existing.id === item.id ? item : existing))
        : [item, ...items];
    });
  }

  async #load(): Promise<void> {
    this.#error.set(undefined);
    try {
      let items: T[];
      let changes: number;
      do {
        changes = this.#changes;
        items = await this.#fetch();
        // An answer from before a change that was made meanwhile would undo it on the screen.
      } while (changes !== this.#changes);
      this.#items.set(items);
    } catch (error) {
      this.#error.set(error);
    }
  }
}
