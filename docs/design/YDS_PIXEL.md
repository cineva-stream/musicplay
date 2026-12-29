# MusicPlay Design System — Tokenized & Pixel Art Theme (`YDS_PIXEL`)

**Status:** Active (branch `feat/ui-tokens-customizer`)  
**Companion to:** [YDS.md](YDS.md)

MusicPlay supports runtime visual customization through `MusicPlayDesignTokens` (`LocalMusicPlayDesignTokens`), enabling three distinct material modes on top of the shared YDS component library.

---

## 1. Material Modes & Presets

| Preset (`MusicPlayDesignPreset`) | Surface Character | Corners | Hard Shadow | Blur Effects |
| :--- | :--- | :--- | :--- | :--- |
| **`DEFAULT`** | Translucent matte glass (`glassBackground`, `0.7.dp` border) | Rounded (`CornerBasedShape`) | Off | Enabled |
| **`STRICT_MONOCHROME`** | High-contrast monochrome surfaces and borders | Crisp minimal radius | Optional / Off | Minimal |
| **`PASTEL_PIXEL`** | Opaque stepped pixel surfaces (`alpha = 1f`), strong borders, dynamic accent preserved | Stepped pixel corners (`pixelCornersEnabled = true`) | On (`hardShadowEnabled = true`) | Disabled globally |

---

## 2. `MusicPlayDesignTokens` Contract

- Serializable model (`schemaVersion = 1`) normalized via `sanitized()` and stored via `MusicPlayDesignTokensCodec` (`UiDesignTokensKey`).
- Provided at the app root via `LocalMusicPlayDesignTokens` (`MusicPlayApp` -> `ArchiveTuneTheme`).
- Core fields:
  - **Geometry:** `cardSpacingDp`, `cardPaddingDp`, `sectionSpacingDp`, `cornerRadiusDp`, `artistCornerRadiusDp`, `borderWidthDp`
  - **Surfaces:** `surfaceBorderAlpha`, `bgEffectAlpha`
  - **Pixel flags:** `pixelCornersEnabled`, `pixelStepDp` (`2`, `3`, `4` dp), `hardShadowEnabled`
  - **Typography & palette:** optional custom font (`.ttf`/`.otf` in `filesDir/fonts/`), optional accent override (`customAccentHex`, `null` keeps dynamic album-art accent in `PASTEL_PIXEL`).

---

## 3. Pixel Geometry & Rendering Rules

1. **Integer-aligned stepped corners:**
   - Use `PixelCornerShape` (backed by precomputed `InsetsCache`) and shared geometry helpers (`computePixelBoxGeometry`, `drawMusicPlayPixelDynamicFill`, `drawMusicPlayPixelDynamicBorder`, `drawPixelTopHighlight`) instead of ad-hoc `Path` outlines.
   - Use `musicPlayPixelClippedCover` / `useTrueClip` when clipping artwork or avatars over photos and gradients.
2. **Opaque surfaces & hard shadows:**
   - Pixel-mode cards, sheets, pills, and controls use opaque fills (`alpha = 1f`) derived from `LocalMusicPlaySurfaceColor` / `LocalMusicPlayArtworkSurfaceColor` / `MaterialTheme.colorScheme`.
   - `musicPlayHardShadow` is rendered strictly opaque via `drawWithCache` and remains stationary during press offset (`ModifierLocalMusicPlayPressOffset`).
   - Add bottom/end padding inside horizontal/vertical containers so `musicPlayHardShadow` is never clipped by parent bounds.
3. **Segmented lists:**
   - Keep `alwaysSegmented = true` with a `3.dp` inter-row gap (no flat divider lines).
   - For `First`/`Middle` rows, use right-edge segment shadow handling so shadows do not bleed into the gap.
4. **No blur in Pixel Art mode:**
   - When `pixelCornersEnabled` is enabled, backdrop/progressive blur layers (`ScaffoldShell`, `GlassKit`, `ProgressiveBlur`, `HeroDownscaledBlur`, `PlayerCoverGlow`) are disabled to preserve crisp pixel edges and frame pacing.

---

## 4. Shared Controls & Modifier Order

All shared controls read `LocalMusicPlayDesignTokens.current` internally instead of duplicating pixel variants per screen:

- **Buttons & chips:** `MusicPlayButton`, `MusicPlayIconButton`, `MusicPlayChip`, `MusicPlaySortPill`, `MusicPlayPixelPlayButton`
- **Toggles & sliders:** `MusicPlayGooSwitch` (pixel track/border + square stepped thumb, no goo bridge), `MusicPlayElasticSlider` (supports `steps`)
- **Overlays & chrome:** `FloatingNavigationToolbar`, `NavigationDragSelectorOverlay`, `OverlayCapsuleShell`, `MusicPlayPopupSheet` (`yumaPixelSheetSurface`), `MiniPlayerPixelSnake`
- **Icons:** pixel heart icons (`MusicPlayFavoriteIcon`) and orthogonal 24×24 player transport icons (`ic_*_pixel.xml`)

**Modifier order invariant:**
1. Interaction (`.musicPlayClickable(...)` / `.musicPlayCombinedClickable(...)` / `.yumaToggleable(...)`)
2. Shadow / surface (`.musicPlayHardShadow(...)`, `.musicPlayGlassCard(...)` / `.musicPlayPixelSurface(...)`)
3. Clipping (`.clip(...)` / `.clipToBounds()` on scroll viewports under sticky headers)

---

## 5. `MusicPlayGlobalMascotOverlay`

- Interactive sprite overlay rendered above app content (`musicplay_dj`, `musicplay_drag`, `musicplay_drop`, `musicplay_listen`, `musicplay_pause`, `musicplay_sleep`, `musicplay_like`, `musicplay_tap`) using `FilterQuality.None` and explicit `.milliseconds` frame timings.
- Dragging, edge-snapping, free vertical placement, dismiss-to-close (5-minute cooldown with snackbar restore), and position persistence are owned by `MusicPlayMascotOverlayState` / `MusicPlayMascotPositionStore`.
- Settings toggle (`pixelMascotOverlayEnabled`) and `Restore mascot now` belong in `UI Customizer` under `Style & Mascot`.

---

## 6. Customization UX Rules

- `UI Customizer` (`settings/appearance/theme_creator`) is the single home for presets, `Style & Mascot` toggles, geometry sliders, custom font import, and JSON import/export.
- Slider updates write to `PreferenceStore` only in `onValueChangeFinished` to avoid frame drops while scrubbing.
- Scrollable content below the pinned `MusicPlay Sample` preview must apply `clipToBounds()`, and the preview container must reserve bottom padding for `musicPlayHardShadow`.
