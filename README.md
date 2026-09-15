# Currency FX SD
Live Currency Converter with 160+ world currencies &amp; search modal 
Currency Converter Application Walkthrough
A modern, responsive, and feature-complete Currency Converter web application built with React, Vite, Tailwind CSS, and Chart.js.

New: User Account & Username System
Sign In & Create Username:

Modal with Sign In and Create Account tabs.
Choose a unique username and password.
Includes a 1-click Demo Account (@ahmed) for instant testing.
Session persistence using localStorage.
User Profile in Navbar:

Displays user avatar with custom initial badge and username @username.
Dropdown menu showing display name, active status, and Sign Out action.
Personalized Experience:

Hero header displays personalized greetings (e.g. Welcome back, Ahmed! 👋).
Automatically loads and saves user-specific base currency and favorite watchlist pairs.
All Application Features
Real-Time FX Conversion:

Live bi-directional currency calculation as you type.
Quick currency swap button with smooth rotation.
Real-time exchange rate calculation with direct and inverse rates.
Quick preset chips ($50, $100, $500, $1,000, etc.).
One-click copy for conversion results.
Searchable Currency Picker:

Supports 160+ world currencies with country flags, currency symbols, and full names.
Search by code, currency name, or country.
Interactive Historical Trend Charts:

Powered by Chart.js with responsive gradient fill and custom tooltips.
Toggle between 7D, 1M (30 days), and 1Y (365 days) trend spans.
High, low, and average rates with percentage change badge.
Multi-Currency Watchlist:

Convert amounts into multiple favorite target currencies at once.
Add or remove custom currencies directly.
Offline Caching & Resilience:

Local caching in localStorage with offline network indicators and fallback rates.
Dark / Light Mode:

Seamless toggle with state persistence.
File Structure
src/services/authService.js
 - Account registration, login verification, session storage, and preference persistence.
src/components/AuthModal.jsx
 - Modal dialog for sign-in, username creation, password toggle, and demo login.
src/components/Navbar.jsx
 - Navbar with user profile menu, avatar initial, and sign-in button.
src/App.jsx
 - Master container with user state and personalized welcome header.
src/services/currencyApi.js
 - Rate fetching, historical trends, and offline cache logic.
src/constants/currencies.js
 - Currency dictionary with codes, names, symbols, and flags.
src/components/ConverterCard.jsx
 - Main conversion card.
src/components/CurrencySelectorModal.jsx
 - Searchable modal for choosing currencies.
src/components/HistoricalChart.jsx
 - Interactive historical rate trend line chart.
src/components/Watchlist.jsx
 - Multi-currency comparison grid.
Verification & Status
Build: npm run build bundled successfully without errors.
Dev Server: Running live on http://localhost:3000/.
