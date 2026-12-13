## Batch 395 (nieuw — 2026-12-13)
- NetworkQualityBar verbeterd: duidelijker transport-label, latency prominenter, score-kleur (groen/geel/rood). Betere real-time updates.
- Voorstel home declutter: collapsible categorieën binnen HomeExtras (EQ / ANC / Safety / Scenes) voor minder scroll.
- TunerNet: extra check voor NET_CAPABILITY_NOT_RESTRICTED + snellere qualityScore.

## Batch 394 (nieuw — 2026-12-11)
- EqCurveVisualizer verbeterd: cubic Bezier smoothing voor soepelere curve, frequentie-labels (31Hz-16kHz), stippen op bands. Hogere hoogte voor labels.

## Batch 393 (nieuw — 2026-12-09)
- ParametricEqBar geïntegreerd in SoundMaxApp HomeExtrasBar (na EqShapeBar). Live Harman parametric curve + strength slider + EqCurveVisualizer nu direct op Home.

## Batch 392 (nieuw — 2026-12-09)
- ParametricEqBar: Compose UI voor parametric Harman curve, strength slider, live EqCurveVisualizer. Apply via viewModel. Klaar voor Home-integratie.

## Batch 391 (nieuw — 2026-12-09)
- ParametricEq: convert parametric bands (freq/gain/Q) to 10-band graphic EQ via peaking response approx. Sample Harman curve. Betere EQ controle voor AutoEQ parametric of geavanceerde presets. Klaar voor UI-integratie.

## Batch 390 (nieuw — 2026-12-08)
- SounmaxWidgetProvider: live batterij uit BatteryHistory (laatste + gemiddelde) + ETA-uren. Geen placeholder meer.

## Batch 389 (nieuw — 2026-12-06)
- ParametricEq: convert parametric bands (freq/gain/Q) to 10-band graphic EQ. Sample Harman curve. Betere EQ controle.

## Batch 388 (nieuw — 2026-12-06)
- CodecStatusBar geïntegreerd op Home (na NetworkQualityBar). Live A2DP codec + sample rate zichtbaar. Monitor via remember in SoundMaxApp. Auto-refresh 5s.

## Batch 387 (nieuw — 2026-12-05)
- CodecStatusBar: Compose UI voor live A2DP codec (SBC/AAC/aptX/LDAC/LC3) + sample rate. Auto-refresh elke 5s. Klaar voor Home-integratie.

## Batch 386 (nieuw — 2026-12-04)
- TunerNet v2: verbeterde qualityScore met latency-schatting (estimatedLatencyMs), fijnere bandwidth tiers, en betere penalties voor congestie/roaming. Label toont nu ~latency. Betere cloud-beslissingen voor GeminiAudioTuner.

## Batch 385 (nieuw — 2026-12-04)
- NetworkQualityBar verbeterd: LinearProgressIndicator voor score (0-100), betere spacing en visualisatie. Real-time via NetworkCallback.

## Batch 384 (nieuw — 2026-12-04)
- NetworkQualityBar: live netwerkscore (0-100) + label via TunerNet. Geïntegreerd op Home na TodayStatusBar. Real-time updates via NetworkCallback.

## Batch 383 (nieuw — 2026-12-03)
- MainActivity.kt gefixt: juiste Compose entry point met viewModels() en SoundMaxApp. App start nu correct.
- Verbeterde netwerkchecks voorbereid voor GeminiAudioTuner (ConnectivityManager + real internet/Wi-Fi detectie).

## Batch 382 (nieuw — 2026-12-02)
- CodecStatusMonitor: leest actuele A2DP codec (SBC/AAC/aptX/LDAC/LC3) via reflection + StateFlow. Sample rate ook beschikbaar.
- EqCurveVisualizer: Compose Canvas grafiek voor 10-band EQ gains. Direct bruikbaar in EQ schermen.

## Batch 381 (nieuw — 2026-12-01)
- GeofenceBar geïntegreerd in SoundMaxApp HomeExtrasBar (na PlacePinBar). Locatie-gebaseerde EQ/ANC zones nu direct beschikbaar op Home.

## Batch 380 (nieuw — 2026-11-30)
- GeofenceBar: Compose UI om Home/Work zones te zetten via huidige locatie. Status updates. Integreer in Home.

## Batch 379 (nieuw — 2026-11-30)
- SounmaxWidgetProvider: homescreen widget met ANC-status + one-tap toggle. Klik opent app. Batterij placeholder.

## Batch 378 (nieuw — 2026-11-28)
- SoftwareAncBar daadwerkelijk geïntegreerd in SoundMaxApp HomeExtrasBar (na EqShapeBar). Controller via remember. Klaar.

## Batch 377 (nieuw — 2026-11-28)
- Software ANC geïntegreerd in HomeExtrasBar (na EqShapeBar). Controller via remember in SoundMaxApp. Klaar voor gebruik.

## Batch 376 (nieuw — 2026-11-28)
- SoftwareAncBar UI verbeterd: betere Card elevation, spacing, dynamische status teksten (spraak vs ruis), error kleur voor permissie, label voor sterkte. Klaar voor Home-integratie.

## Batch 375 (nieuw — 2026-11-27)
- SoftwareAncController v3: actieve phase-inverted noise playback via AudioTrack voor echte software ANC. NoiseSuppressor integratie (indien beschikbaar). Snellere loop (20ms), betere speech/noise discriminatie. Metrics blijven voor AmbientEqAdapter.

## Batch 374 (nieuw — 2026-11-27)
- SoftwareAncBar verbeterd: runtime RECORD_AUDIO permission request via ActivityResultContracts. Toggle vraagt permissie indien nodig, status update.

## Batch 373 (nieuw — 2026-11-27)
- SoftwareAncController v2: robuustere adaptive noise floor, crest-factor speech detection, SNR metrics. Minder false triggers bij spraak.
- SoftwareAncBar: Compose UI met toggle, strength-slider, live noise/SNR/speech status. Klaar voor integratie in Home.

## Batch 372 (nieuw — 2026-11-25)
- SoftwareAncController: real-time mic-based noise reduction (Quietly-style). Adaptive noise floor, RMS/dB metrics, strength control. Requires RECORD_AUDIO. Feeds AmbientEqAdapter / volume ducking.

## Batch 371 (nieuw — 2026-11-25)
- NoiseDoseTracker: cumulative hearing dose (NIOSH/ISO-inspired, 85 dB/8h = 100%). Volume-based estimate + 80%/100% waarschuwingen. Resets daily.
- Integreer met volume-observer of MediaSession voor real-time updates.

## Batch 370 (nieuw — 2026-11-24)
- AmbientEqAdapter: dynamische EQ-aanpassing op basis van ambient noise (mids boost bij noise, clarity in stilte). Integreert met AdaptiveMicAnc.

## Batch 369 (nieuw — 2026-11-24)
- HearingTest verbeterd: correcte L/R channel panning (pan=-1/1) + iets hogere boost (4dB) bij niet-gehoord. Betere stereo test.

## Batch 368 (nieuw — 2026-11-23)
- HearingTest: pure-tone test (31-16kHz) per ear. Genereert gepersonaliseerde 10-band EQ compensatie op basis van audibility. Simpele boost bij niet-gehoord.

## Batch 367 (nieuw — 2026-11-23)
- GeofenceReceiver: BroadcastReceiver voor enter/exit transitions. PendingIntent gekoppeld in GeofenceProfiles.
- Zones passen nu EQ-slot + ANC toe bij binnenkomst.

## Batch 366 (nieuw — 2026-11-22)
- GeofenceProfiles: location-based EQ/ANC switching (home/work zones via GeofencingClient). Auto-apply on enter/exit.

## Batch 365 (nieuw — 2026-11-22)
- BatteryHistory ETA: blend lineaire regressie met nominale capaciteit (ANC on ~40h / off ~80h voor TAH6519). Robuuster bij weinig data.

## Batch 364 (nieuw — 2026-11-20)
- OnDeviceEqSuggester: Gemini Nano via ML Kit Prompt API voor offline/privacy EQ-suggesties.
- GeminiAudioTuner: probeert eerst on-device Nano, dan cloud, dan lokale fallback.

## Batch 363 (nieuw — 2026-11-20)
- Verbeterde lokale AI-fallbacks in GeminiAudioTuner: meer genre-detectie (drill, edm, podcast, cinema, gaming) + preciezere Harman-presets.
- AutoEqStrength: soepelere log-interpolatie + veiliger preamp (0.75x) tegen clipping.
- SpatialAudio: batterij-aware auto-uit bij <15% + head-tracking status in WhyNow.
- Nieuwe functie: QuickSpatialToggle — één-tik spatial + tracking aan/uit met persistentie.

## Batch 362 (nieuw — 2026-11-16)
- GeminiVoiceController: natural language commands for ANC (hoog/laag/transparantie), EQ presets, Spatial on/off, scenes (Focus/Night/Commute). Fallback to GeminiAudioTuner.
- Klaar voor Gemini AppFunctions / voice overlay integratie.

## Batch 361 (nieuw — 2026-11-14)
- SpatialAudioController v2: OnSpatializerStateChangedListener + OnHeadTrackerAvailableListener, preference-persistent toggle (spatializer_on / head_tracking), battery-aware auto-disable via applyBatterySaver.
- SpatialToggleBar: Compose UI switches voor spatial audio en head tracking + status.
- Integratie met bestaande HeadTrackerHolder (phone rotation-vector).

## Batch 360 (nieuw)
- AutoEqImport: parse AutoEQ GraphicEQ / point lists → 10-band EqPreset.
- Strength 0–100%, safe preamp, EqPersist save, sample TAH6519 curve.

## Volgende
- Auto-ANC veldtest
- Find-beep GATT-payload (hardware)
- HearingTest UI + save to EqPersist
- Betere real-time ConnectivityManager checks in AI tuner
- AutoEQ database integratie (duizenden profielen)
- App-specifieke profielen auto-toepassen bij foreground
- Home scherm declutter: collapsible categorieën voor extras
