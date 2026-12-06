# avwsfetest

Android sample built for a technical assessment: browse products, manage a cart, sign in, and place a local checkout against the [Fake Store API](https://fakestoreapi.com).

## Stack

- Kotlin, Jetpack Compose, Material 3  
- MVVM + `StateFlow` / `ApiState`  
- Hilt, Retrofit, kotlinx.serialization  
- Room (cart & orders), DataStore (session)  
- Navigation Compose  

## Features

- Product list with search and inline quantity + add to cart  
- Product detail  
- Guest browsing; add to cart requires sign-in  
- Login / register (register uses Fake Store `POST /users`)  
- Cart, checkout, order summary (persisted locally)  
- Logout clears session, cart, and orders  
- API logging in Logcat: filter tag **`FakeStoreAPI`**

## Run

1. Open the project in Android Studio.  
2. Sync Gradle, run on emulator or device (minSdk 24).  

Or from the project root:

```bash
./gradlew installDebug
```

## Demo sign-in

Fake Store test user (debug builds also show this on the login screen):

| Field    | Value      |
|----------|------------|
| Username | `mor_2314` |
| Password | `83r5^_`   |

> New accounts from **Register** are accepted by the API but **cannot** be used to log in on Fake Store. Use the demo user above to test cart and checkout.

## Screenshots

| Products | Add to cart |
|----------|-------------|
| ![Products](docs/screenshots/01-products.png) | ![Added to cart](docs/screenshots/02-products-cart-snackbar.png) |

| Product detail | Cart |
|----------------|------|
| ![Product detail](docs/screenshots/03-product-detail.png) | ![Cart](docs/screenshots/04-cart.png) |

| Order summary |
|---------------|
| ![Order summary](docs/screenshots/05-order-summary.png) |

## Project layout (high level)

```
app/src/main/java/com/example/avwsfetest/
  di/                 # Hilt modules
  network/            # Retrofit ApiService
  repository/         # Data access
  data/local/         # Room, DataStore
  presentation/       # Screens, ViewModels, navigation
```