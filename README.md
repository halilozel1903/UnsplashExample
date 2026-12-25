# Unsplash Example

[![CI](https://github.com/halilozel1903/UnsplashExample/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/UnsplashExample/actions/workflows/ci.yml)

An Android app that shows the latest photos from [Unsplash](https://unsplash.com) and searches all of them. Written in Kotlin with Jetpack Compose, Retrofit and Coil.

## Screenshots

| Photos | Photos | Photos |
| :---: | :---: | :---: |
| <img src="screenshots/screen1.png" width="220" alt="Photo grid"> | <img src="screenshots/screen2.png" width="220" alt="Photo grid"> | <img src="screenshots/screen3.png" width="220" alt="Photo grid"> |

These were taken with an earlier version of the app.

## Features

- A grid in which every photo keeps its shape
- More photos when you come to the end
- Search in all of Unsplash
- A page for each photo with the name of the photographer and a link to Unsplash
- Clear messages for a missing connection, a wrong key and a used up limit

## Set up the access key

1. Create an app on [unsplash.com/oauth/applications](https://unsplash.com/oauth/applications) and copy its access key.
2. Add it to `local.properties` in the root of the project. Git ignores this file, so the key stays on your computer:

   ```properties
   UNSPLASH_ACCESS_KEY=your_key
   ```

An environment variable with the same name works too. A demo key allows 50 requests an hour.

## How it is built

| Part | What it does |
| --- | --- |
| [`UnsplashService`](app/src/main/java/com/halil/ozel/unsplashexample/data/UnsplashService.kt) | The API with Retrofit and kotlinx.serialization |
| [`PhotosViewModel`](app/src/main/java/com/halil/ozel/unsplashexample/PhotosViewModel.kt) | Search and pages in one `StateFlow` |
| [`PhotosScreen`](app/src/main/java/com/halil/ozel/unsplashexample/PhotosScreen.kt) | The grid and the page of a photo |

The [tests](app/src/test/java/com/halil/ozel/unsplashexample/UnsplashServiceTest.kt) use a local web server and need no key.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/UnsplashExample.git
cd UnsplashExample
./gradlew installDebug
```

## License

MIT, see [LICENSE](LICENSE).
