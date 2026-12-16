# Souk Hiraf | سوق الحرف

**Tunisia's artisan marketplace.** An Android app that connects home-based artisans with local shop owners (cafés, boutiques, concept stores) who want to source handmade products.

> Many home makers have no time to look for shops to sell to, and many shops struggle to find reliable local makers. Souk Hiraf connects the two: artisans publish their products, shop owners discover and order them, and both sides follow the order from request to delivery.

<p align="center">
  <img width="180" alt="Home page" src="https://github.com/user-attachments/assets/dc4ed42f-b71f-4a03-bd16-2be1da2bdd12" />
  <img width="180" alt="Sign in" alt="image"  src="https://github.com/user-attachments/assets/c6d05ed7-dff9-4c0f-a206-ca6dafcd4f83" />
  <img width="180" alt="Artisan profile" src="https://github.com/user-attachments/assets/40310efd-f51d-4dcd-b69d-3b664122c998" />
  <img width="180" alt="Order list" src="https://github.com/user-attachments/assets/61a2f675-eb6a-405e-9037-485855791a43" />
</p>

## Features

### Authentication and roles
- 3-step registration: basic info → role (**Shop Owner** or **Artisan**) → professional profile (shop name, business type, sourcing categories, notes)
- Passwords hashed with **BCrypt** (no plaintext storage)
- Persistent login with `SharedPreferences`
- Role-based screens and permissions

### For artisans
- Create and edit products with an image gallery, description, category and price
- **Soft delete**: archived products (`is_deleted = 1`) disappear from the public catalog but stay in the database, and can be restored at any time
- Active / Archived tabs on the profile
- Accept and manage incoming orders

### For shop owners
- Home feed with **search** (debounced), **category chips**, **city filter** and **sorting** (latest, price ascending, price descending, top rated)
- **Pagination with infinite scroll** (`LIMIT` / `OFFSET`) so the feed stays fast as the catalog grows
- Product details, artisan profile, favorites
- Place orders with automatic total calculation
- Rate and review completed orders

### Orders
- Order lifecycle: `NEW / PENDING → ACCEPTED → IN_PROGRESS → READY → COMPLETED` (or `CANCELLED`)
- When an artisan archives a product, a single **atomic SQLite transaction** cancels all pending orders for it, while accepted and completed orders are kept
- Business rules: an archived product cannot be ordered, and an order whose product was deleted cannot be accepted
- Ratings (1 to 5 stars + comment) unlocked only after an order is `COMPLETED`; the status badge then becomes *Reviewed ⭐⭐⭐⭐⭐*

### Other
- Fully bilingual: **English and French** (`strings.xml` and `values-fr/strings.xml`), following the system language
- Instant tab navigation with a bottom navigation bar (Home, Orders, Messages, Profile, Settings)
- Offline-first: all data stored locally with **SQLite**

## Tech stack

| Area | Technology |
|---|---|
| Platform | Android (Java) |
| Local storage | SQLite (`DatabaseHelper`) |
| Security | BCrypt password hashing |
| Session | SharedPreferences |
| UI | Material Components, RecyclerView + `ConcatAdapter`, View Binding |
| Images | Glide |
| Localization | Android resources (EN / FR) |

## Project structure

```
app/src/main/java/com/example/myapplication/
├── data/          DatabaseHelper, SessionManager
├── model/         Product and other data classes
├── ui/
│   ├── adapters/  HeaderAdapter, ProductAdapter, ...
│   ├── artisan/   Artisan screens (profile, products, orders)
│   └── shop/      Shop owner screens (home, product details, orders)
└── util/          NavigationUtils and helpers
```

## Getting started

### Requirements
- Android Studio (latest stable version)
- JDK 17 or higher
- An emulator or a physical device running Android [minSdk] or higher

### Run the project
```bash
git clone https://github.com/eya568/SoukHiraf.git
cd SoukHiraf
```
1. Open the project in Android Studio.
2. Let Gradle sync finish.
3. Select a device and click **Run ▶**.

No backend or API key is needed: the app stores its data locally.

## Roadmap
- [ ] Filter bottom sheet (price range, minimum rating, city) combined with the existing filters
- [ ] Richer product info: minimum order quantity, lead time, availability, delivery options
- [ ] Real-time messaging between artisans and shop owners
- [ ] Remote backend and sync
- [ ] Push notifications for order updates

## Author

**Eya Soyed**, mobile development course project.


