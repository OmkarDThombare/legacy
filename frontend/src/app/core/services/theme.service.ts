import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  darkMode = signal<boolean>(false);

  constructor() {
    this.initTheme();
  }

  toggleTheme(): void {
    this.darkMode.update(val => {
      const newVal = !val;
      this.setThemeClass(newVal);
      localStorage.setItem('theme', newVal ? 'dark' : 'light');
      return newVal;
    });
  }

  private initTheme(): void {
    const saved = localStorage.getItem('theme');
    const systemPrefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    const isDark = saved === 'dark' || (!saved && systemPrefersDark);
    
    this.darkMode.set(isDark);
    this.setThemeClass(isDark);
  }

  private setThemeClass(isDark: boolean): void {
    const root = document.documentElement;
    if (isDark) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }
}
