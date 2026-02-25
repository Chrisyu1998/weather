# Weather Desktop App

A desktop Weather application built with **Java 21**, **JavaFX**, and **Maven**.

## Features

- **Initial load**: Uses [ip-api.com](http://ip-api.com/) to detect your city from your IP and shows local weather.
- **Search**: Type a city name in the search field and press Enter for manual lookup.
- **Units**: Toggle between Celsius and Fahrenheit (top-right).
- **UI**: Dark theme with rounded corners; all styling in `src/main/resources/style.css`.

## Requirements

- **JDK 21**
- **OpenWeatherMap API key** (free at [openweathermap.org/api](https://openweathermap.org/api))

## API Key

The app reads your OpenWeatherMap API key from a **`.env`** file in the project root (recommended). `.env` is listed in `.gitignore` so your key is never committed.

1. Copy the example and add your key:
   ```bash
   # In the project root, edit .env:
   OPENWEATHER_API_KEY=your_actual_key_here
   ```
2. Run from the project root so the app can find `.env`:
   ```bash
   mvn javafx:run
   ```

Fallbacks (if `.env` is missing or the key is not set):

- **System property**: `-Dopenweather.api.key=YOUR_API_KEY`
- **Environment variable**: `OPENWEATHER_API_KEY`

## Build & Run

```bash
# Compile
mvn compile

# Run (reads API key from .env in project root)
mvn javafx:run
```

## Project layout

- `.env` — API key (not committed; see `.gitignore`)
- `src/main/java/com/weather/app/` — Application, view controller, service, config, models
- `src/main/resources/style.css` — Dark-mode styles
- `pom.xml` — Java 21, JavaFX, Gson

API calls run on background threads (`Task`); UI updates use `Platform.runLater()` so the interface stays responsive.
