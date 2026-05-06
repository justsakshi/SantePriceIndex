# 🛒 Sante Price Index

A vendor intelligence Android app for small sellers in weekly village markets (Santes).

Helps vendors buy smart from city Mandis and sell at the right price — no more guessing.

---

## The Problem

Small vendors buy produce from city Mandis but have no way to know the fair selling price for their village market. They either sell too cheap and lose profit, or too expensive and lose customers.

## The Solution

Sante Price Index aggregates Mandi prices and calculates a **Recommended Retail Price (RRP)** by adding transport cost and profit margin — giving vendors a data-backed price to sell at.

---

## Features

- **Price Watch** — Today's Mandi prices for vegetables and fruits with trend indicators
- **Profit Calculator** — Enter your transport cost and quantity to get a suggested selling price
- **Price Trends** — 7-day price trend chart to decide when to buy or hold stock
- **Digital Price Board** — Full-screen high-contrast display to show prices to customers

---

## Tech Stack

- Kotlin + Android SDK
- Firebase Realtime Database
- Material Design 3
- View Binding

---

## Setup

1. Clone the repo
2. Add your `google-services.json` from Firebase Console into `app/`
3. Import seed data from `firebase_seed_data.json` into your Firebase Realtime Database
4. Build and run
