<div align="center">
  <img src="assets/flights-black.png#gh-light-mode-only" alt="Light Mode Flights Title" height="350">
  <img src="assets/flights.png#gh-dark-mode-only" alt="Dark Mode Flights Title" height="350">
</div>

A flight-status lookup tool for the Light Phone III, built with the [Light SDK](https://github.com/lightphone/light-sdk).

Search by flight number to view available flight status and departure and arrival details.

Recent searches are saved locally.

<div align="center">
  <img src="assets/status-black.png#gh-light-mode-only" alt="Light Mode Flight Status" height="120">
  <img src="assets/status.png#gh-dark-mode-only" alt="Dark Mode Flight Status" height="120">
</div>

Flights uses AeroDataBox through [RapidAPI](https://rapidapi.com/aedbx-aedbx/api/aerodatabox). Add your RapidAPI key in the app's Settings. The key is stored on your device and sent with API requests.

Flight-number searches and API-usage checks are sent to RapidAPI to retrieve results.

<div align="center">
  <img src="assets/secure-black.png#gh-light-mode-only" alt="Light Mode Secure API Key" height="185">
  <img src="assets/secure.png#gh-dark-mode-only" alt="Dark Mode Secure API Key" height="185">
</div>

Flights has no app-operated backend, analytics, or advertising.

### Gallery

<div align="center">
  <img src="assets/search.png" alt="Flight search screen" width="30%">
  <img src="assets/history.png" alt="Flight history screen" width="30%">
  <img src="assets/settings.png" alt="Flight settings screen" width="30%">
</div>

### Development

See the [Light SDK README](https://github.com/lightphone/light-sdk/blob/main/README.md) for SDK setup, build, and run instructions.

For the optional Nix development environment and emulator scripts, see [`local-dev/README.md`](local-dev/README.md).

---

<p align="center">
  <sub>
    <em>Enjoying Flights? Consider <a href="https://github.com/sponsors/zduvall">sponsoring its development</a> to help keep the project flying!</em>
  </sub>
</p>
