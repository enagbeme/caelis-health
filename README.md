# 📊 Caelis Health — Clinical Analytics Dashboard

A Spring Boot analytics dashboard that surfaces operational and clinical insights from synthetic patient data — designed to demonstrate the kind of reporting work Epic analysts and healthcare IT teams do every day.

## What it shows
- **KPI overview** — total patients, providers, visits, no-show rate, average wait time, last-30-day volume
- **Visit volume** — daily trend over 30 days
- **Top diagnoses** — most frequent across all visits
- **Top medications prescribed**
- **Visits by department**
- **Visit status breakdown** — Completed / No-Show / Cancelled
- **Patient demographics** — gender split, age-group distribution

## Tech stack
- **Java 17 + Spring Boot 3.3**
- **Spring Data JPA** + **H2** (in-memory, PostgreSQL mode)
- **Thymeleaf** for server-side rendering
- **Chart.js 4** for interactive charts
- **Modern dark UI** with glassmorphism + animated KPI cards

## Run it
```bash
mvn spring-boot:run
```
Open http://localhost:8089

On first boot, **500 synthetic patients**, **12 providers**, and **2000 visits** are auto-generated for the last 180 days using deterministic seeds (so the data is the same on every run).

## Project layout
```
caelis-health/
├── src/main/java/com/caelis-health/
│   ├── CaelisApplication.java
│   ├── model/                     ← Patient, Provider, Visit
│   ├── repository/                ← JPA repos with custom analytics queries
│   ├── service/AnalyticsService   ← aggregates raw queries into UI payloads
│   ├── controller/                ← dashboard page + JSON API
│   └── bootstrap/DataSeeder       ← synthetic data generator
└── src/main/resources/
    ├── application.yml
    ├── templates/dashboard.html
    └── static/
        ├── css/style.css
        └── js/dashboard.js
```

## API endpoints
| Endpoint | Returns |
|----------|---------|
| `GET /api/analytics/kpis` | headline KPIs |
| `GET /api/analytics/top-diagnoses?limit=10` | top diagnoses by count |
| `GET /api/analytics/top-medications?limit=8` | most-prescribed meds |
| `GET /api/analytics/visits-per-day?days=30` | daily visit volume |
| `GET /api/analytics/status-breakdown` | Completed / No-Show / Cancelled |
| `GET /api/analytics/visits-by-department` | visit volume by dept |
| `GET /api/analytics/patients-by-gender` | demographics split |
| `GET /api/analytics/patients-by-age` | age-bucket distribution |

## Notes
- All data is synthetic — no real patient information involved
- Designed as a portfolio project demonstrating healthcare analytics skills relevant to Epic Reporting Workbench, Cogito, and similar EHR reporting tools
