import { Component, computed, effect, inject, signal, WritableSignal } from '@angular/core';
import { PrimeNG } from 'primeng/config';
import { $t, updatePreset, updateSurfacePalette } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';
import Material from '@primeuix/themes/material';
import Lara from '@primeuix/themes/lara';
import Nora from '@primeuix/themes/nora';
import { NgClass } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SelectButtonChangeEvent } from 'primeng/selectbutton';
import { ToggleSwitch } from 'primeng/toggleswitch';
import { AuraBaseTokenSections } from '@primeuix/themes/aura/base';
import { LaraBaseTokenSections } from '@primeuix/themes/lara/base';
import { MaterialBaseTokenSections } from '@primeuix/themes/material/base';
import { NoraBaseTokenSections } from '@primeuix/themes/nora/base';
import { ThemeService } from '../../../../core/services/theme/theme.service';

const allPresets = {
  Aura,
  Material,
  Lara,
  Nora,
};

type PresetPalettes = Omit<
  | AuraBaseTokenSections.Primitive
  | MaterialBaseTokenSections.Primitive
  | LaraBaseTokenSections.Primitive
  | NoraBaseTokenSections.Primitive,
  'borderRadius'
>;

type Color = keyof PresetPalettes;
const availablePrimaryColors: Color[] = [
  'emerald',
  'green',
  'lime',
  'red',
  'orange',
  'amber',
  'yellow',
  'teal',
  'cyan',
  'sky',
  'blue',
  'indigo',
  'violet',
  'purple',
  'fuchsia',
  'pink',
  'rose',
];
const availableSurfaceColors: Color[] = ['slate', 'gray', 'zinc', 'neutral', 'stone'];

interface Palette {
  0?: string;
  50?: string;
  100?: string;
  200?: string;
  300?: string;
  400?: string;
  500?: string;
  600?: string;
  700?: string;
  800?: string;
  900?: string;
  950?: string;
}

interface ColorPalette {
  color: Color;
  palette: Palette;
}

interface AppState {
  preset: keyof typeof allPresets;
  primary: (typeof availablePrimaryColors)[number];
  surface?: (typeof availableSurfaceColors)[number] | null;
  ripple: boolean;
  rtl: boolean;
}

// TODO [refactor] move logic to ThemeService
// credit to PrimeNg's theme switcher
@Component({
  selector: 'app-configurator',
  imports: [NgClass, FormsModule, ToggleSwitch],
  templateUrl: './configurator.component.html',
  styleUrl: './configurator.component.css',
})
export class ConfiguratorComponent {
  protected readonly themeService = inject(ThemeService);
  protected readonly darkThemeActive = computed(
    () => this.themeService.appearancePreference() === 'dark',
  );
  private readonly config: PrimeNG = inject(PrimeNG);
  private readonly appState: WritableSignal<AppState>;
  protected readonly selectedPreset = computed(() => this.appState().preset);
  protected readonly selectedPrimaryColor = computed(() => {
    return this.appState().primary;
  });
  protected readonly selectedSurfaceColor = computed(() => this.appState().surface);
  protected readonly primaryColorPalettes = computed(() =>
    this.loadColorPalettes(availablePrimaryColors, allPresets[this.appState().preset].primitive),
  );
  protected readonly surfaceColorPalettes = computed(() =>
    this.loadColorPalettes(availableSurfaceColors, allPresets[this.appState().preset].primitive),
  );

  constructor() {
    // load saved state
    const serializedSavedState = localStorage.getItem('appState');
    if (serializedSavedState) {
      const appState = JSON.parse(serializedSavedState) as AppState;
      this.appState = signal(appState);
    } else {
      this.appState = signal({
        preset: 'Aura',
        primary: 'emerald',
        surface: null,
        ripple: false,
        rtl: false,
      });
    }

    // set primary colors
    const primaryColorPalette = this.primaryColorPalettes().find(
      cp => cp.color === this.appState().primary,
    );
    if (primaryColorPalette) {
      this.applyColorPalette('primary', primaryColorPalette);
    }

    // set surface colors
    const surfaceColorPalette = this.surfaceColorPalettes().find(
      cp => cp.color === this.appState().primary,
    );
    if (surfaceColorPalette) {
      this.applyColorPalette('surface', surfaceColorPalette);
    }

    // set preset
    const preset = this.appState().preset;
    this.applyPreset(preset);

    // set RTL
    this.toggleRTL(this.appState().rtl);

    // set ripple
    this.config.ripple.set(this.appState().ripple);

    // make sure ripple is kept aligned in app state
    effect(() => {
      this.appState.update(state => ({ ...state, ripple: this.config.ripple() }));
    });

    // make sure the app state is kept saved in local storage
    effect(() => {
      localStorage.setItem('appState', JSON.stringify(this.appState()));
    });
  }

  protected get rippleActive(): boolean {
    return this.config.ripple();
  }

  protected set rippleActive(value: boolean) {
    this.config.ripple.set(value);
  }

  protected get rtlActive(): boolean {
    return this.appState().rtl;
  }

  protected onRTLChange(value: boolean): void {
    this.appState.update(state => ({ ...state, rtl: value }));
    if (!(document as any).startViewTransition) {
      this.toggleRTL(value);
      return;
    }

    (document as any).startViewTransition(() => this.toggleRTL(value));
  }

  protected updateColors(type: string, colorPalette: ColorPalette, event?: Event): void {
    if (type === 'primary') {
      this.appState.update(state => ({ ...state, primary: colorPalette.color }));
    } else if (type === 'surface') {
      this.appState.update(state => ({ ...state, surface: colorPalette.color }));
    }
    this.applyColorPalette(type, colorPalette);
    event?.stopPropagation();
  }

  protected onPresetChange(event: SelectButtonChangeEvent): void {
    const preset = event.value as keyof typeof allPresets;
    this.applyPreset(preset);
  }

  private loadColorPalettes(colors: Color[], presetPalettes?: PresetPalettes): ColorPalette[] {
    const surfaceColorPalettes: ColorPalette[] = [];
    if (presetPalettes) {
      colors.forEach(color => {
        const palette = presetPalettes[color];
        if (palette) {
          surfaceColorPalettes.push({
            color: color,
            palette: palette,
          });
        }
      });
    }
    return surfaceColorPalettes;
  }

  private toggleRTL(value: boolean): void {
    const htmlElement = document.documentElement;
    if (value) {
      htmlElement.setAttribute('dir', 'rtl');
    } else {
      htmlElement.removeAttribute('dir');
    }
  }

  private getPresetExt() {
    const color = this.primaryColorPalettes().find(cp => cp.color === this.selectedPrimaryColor());

    if (this.appState().preset === 'Nora') {
      return {
        semantic: {
          primary: color?.palette,
          colorScheme: {
            light: {
              primary: {
                color: '{primary.600}',
                contrastColor: '#ffffff',
                hoverColor: '{primary.700}',
                activeColor: '{primary.800}',
              },
              highlight: {
                background: '{primary.600}',
                focusBackground: '{primary.700}',
                color: '#ffffff',
                focusColor: '#ffffff',
              },
            },
            dark: {
              primary: {
                color: '{primary.500}',
                contrastColor: '{surface.900}',
                hoverColor: '{primary.400}',
                activeColor: '{primary.300}',
              },
              highlight: {
                background: '{primary.500}',
                focusBackground: '{primary.400}',
                color: '{surface.900}',
                focusColor: '{surface.900}',
              },
            },
          },
        },
      };
    } else if (this.appState().preset === 'Material') {
      return {
        semantic: {
          primary: color?.palette,
          colorScheme: {
            light: {
              primary: {
                color: '{primary.500}',
                contrastColor: '#ffffff',
                hoverColor: '{primary.400}',
                activeColor: '{primary.300}',
              },
              highlight: {
                background: 'color-mix(in srgb, {primary.color}, transparent 88%)',
                focusBackground: 'color-mix(in srgb, {primary.color}, transparent 76%)',
                color: '{primary.700}',
                focusColor: '{primary.800}',
              },
            },
            dark: {
              primary: {
                color: '{primary.400}',
                contrastColor: '{surface.900}',
                hoverColor: '{primary.300}',
                activeColor: '{primary.200}',
              },
              highlight: {
                background: 'color-mix(in srgb, {primary.400}, transparent 84%)',
                focusBackground: 'color-mix(in srgb, {primary.400}, transparent 76%)',
                color: 'rgba(255,255,255,.87)',
                focusColor: 'rgba(255,255,255,.87)',
              },
            },
          },
        },
      };
    } else {
      return {
        semantic: {
          primary: color?.palette,
          colorScheme: {
            light: {
              primary: {
                color: '{primary.500}',
                contrastColor: '#ffffff',
                hoverColor: '{primary.600}',
                activeColor: '{primary.700}',
              },
              highlight: {
                background: '{primary.50}',
                focusBackground: '{primary.100}',
                color: '{primary.700}',
                focusColor: '{primary.800}',
              },
            },
            dark: {
              primary: {
                color: '{primary.400}',
                contrastColor: '{surface.900}',
                hoverColor: '{primary.300}',
                activeColor: '{primary.200}',
              },
              highlight: {
                background: 'color-mix(in srgb, {primary.400}, transparent 84%)',
                focusBackground: 'color-mix(in srgb, {primary.400}, transparent 76%)',
                color: 'rgba(255,255,255,.87)',
                focusColor: 'rgba(255,255,255,.87)',
              },
            },
          },
        },
      };
    }
  }

  private applyColorPalette(type: string, colorPalette: ColorPalette): void {
    if (type === 'primary') {
      updatePreset(this.getPresetExt());
    } else if (type === 'surface') {
      updateSurfacePalette(colorPalette.palette);
    }
  }

  private applyPreset(preset: keyof typeof allPresets): void {
    this.appState.update(state => ({ ...state, preset: preset }));

    if (this.appState().preset === 'Material') {
      document.body.classList.add('material');
      this.config.ripple.set(true);
    } else {
      document.body.classList.remove('material');
      this.config.ripple.set(false);
    }

    $t()
      .preset(allPresets[preset])
      .preset(this.getPresetExt())
      .surfacePalette(
        this.surfaceColorPalettes().find(cp => cp.color === this.selectedSurfaceColor())?.palette,
      )
      .use({ useDefaultOptions: true });
  }
}
