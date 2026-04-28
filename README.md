# GreenMarketplace Android App

A portfolio-friendly Android project for sustainable item exchange. The app helps users browse, publish, filter, and manage reusable items such as plants, tools, wood, glass, paper, and other recyclable materials.

This repository is a sanitized public version of a team project. Private Firebase configuration, local IDE settings, generated build files, and test credentials are not included.

## My Role

Backend and feature implementation with a focus on Firebase data flow, listing management, and core marketplace interactions.

## Tech Stack

- Java
- Android Studio
- Firebase Auth
- Firebase Firestore
- Android Navigation Component
- Material Components
- RecyclerView

## Features

- Login and signup flow with Firebase Auth.
- Bottom navigation with fragment-based page routing.
- Item listing creation with title, condition, pickup location, price, category, photo selection, and sustainability tags.
- Firebase Firestore integration for listing storage and real-time data sync.
- Explore page with search, category filtering, distance filtering, free-item filtering, and sustainability tag filtering.
- Listing detail page with item information, favorite toggle, and placeholder chat/purchase actions.
- Profile page showing active listings, user listings, achievements, settings entry, and eco metric.
- Sustainability-oriented categories such as Woods, Plastics, Paper, Glass, Local, Organic, Refurbished, Recyclable, Biodegradable, and Reusable.

## Project Structure

```text
.
├── app/
│   └── src/main/
│       ├── java/com/example/greenmarketplace/
│       └── res/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Key Files

- `MainActivity.java`: Main layout, bottom navigation, and navigation controller setup.
- `AddPostingDetailsPage.java`: Listing creation form and Firestore write logic.
- `ExploreDiscoverPage.java`: Explore list, search, tabs, categories, filters, and Firestore listener.
- `ForYouPage.java`: Personalized listing feed, sustainability guides, and eco metric.
- `ProfilePage.java`: User listings, active listings, achievements, and settings navigation.
- `Posting.java`: Core listing data model.

## Firebase Setup

This public portfolio repository does not include `google-services.json`.

To run the project locally, create your own Firebase Android project, enable Firebase Auth and Firestore, then place your generated `google-services.json` file in:

```text
app/google-services.json
```

The file is intentionally ignored by Git to prevent leaking private Firebase configuration.

## Notes

- This repository is intended for resume and portfolio review.
- Some flows are prototype-level and designed to demonstrate Android/Firebase implementation ability.
- The original private team repository is not exposed with its full history or local configuration.
