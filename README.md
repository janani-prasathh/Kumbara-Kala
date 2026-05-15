# Kumbara-Kala 🏺 — Legacy of Clay

**An Android app that turns traditional clay craft into powerful digital story cards.**

---

## 📱 App Overview

Kumbara-Kala is a "Legacy Branding" app for traditional potters. It generates beautiful **Digital Story Cards** for clay items (e.g., *"This Curd Pot maintains pH balance"*) that artisans can share directly on WhatsApp to educate modern buyers about health benefits and heritage.

---

## 🏗️ Project Structure

```
KumbaraKala/
├── app/
│   └── src/main/
│       ├── java/com/kumbarakala/
│       │   ├── adapter/
│       │   │   └── ProductAdapter.java        — RecyclerView adapter for product cards
│       │   ├── model/
│       │   │   ├── Product.java               — Product data model
│       │   │   ├── Artisan.java               — Artisan/potter profile model
│       │   │   ├── DataRepository.java        — Static catalog + default artisan data
│       │   │   ├── GeminiRequest.java         — Gemini API request POJO
│       │   │   └── GeminiResponse.java        — Gemini API response POJO
│       │   ├── ui/
│       │   │   ├── SplashActivity.java        — Branded 2-second splash screen
│       │   │   ├── MainActivity.java          — Hosts bottom nav + fragments
│       │   │   ├── CatalogFragment.java       — Product gallery + card generation trigger
│       │   │   ├── MakerFragment.java         — Editable artisan profile
│       │   │   ├── CardPreviewActivity.java   — Shows generated card; share & save
│       │   │   └── ArtisanViewModel.java      — Shared ViewModel for artisan data
│       │   └── util/
│       │       ├── CardGenerator.java         — Canvas-based 1080×1620 card renderer
│       │       ├── GeminiApiService.java      — Retrofit interface for Gemini API
│       │       ├── RetrofitClient.java        — Retrofit singleton
│       │       └── PrefsManager.java          — SharedPreferences wrapper
│       └── res/
│           ├── layout/                        — All XML layouts
│           ├── drawable/                      — Vector icons + shape backgrounds
│           ├── values/                        — Colors, strings, themes, dimens
│           ├── font/                          — Cormorant Garamond (Google Font)
│           ├── navigation/                    — nav_graph.xml
│           └── xml/                           — FileProvider paths
└── build.gradle                               — Dependencies (Retrofit, Glide, Nav)
```

---

## ⚙️ Setup Instructions

### Step 1 — Open in Android Studio
1. Open **Android Studio** → *Open an Existing Project*
2. Navigate to the `KumbaraKala/` folder → Click **OK**
3. Wait for Gradle sync to complete (~2 minutes first time)

### Step 2 — Add your Gemini API Key *(optional but recommended)*
1. Get a **free API key** at https://aistudio.google.com
2. Open (or create) `local.properties` in the project root
3. Add this line:
   ```
   GEMINI_API_KEY=your_actual_key_here
   ```
4. The app works without a key using built-in benefit data as fallback.

### Step 3 — Set SDK path in local.properties
In `local.properties`, verify or add:
```
sdk.dir=/Users/your_name/Library/Android/sdk       # macOS
sdk.dir=C\:\\Users\\your_name\\AppData\\Local\\Android\\Sdk  # Windows
```

### Step 4 — Run
- Connect a physical Android device (API 26+) **or** start an emulator
- Click ▶ **Run** (Shift+F10)

---

## 🎨 UI Screens

| Screen | Description |
|--------|-------------|
| **Splash** | Terracotta logo, animated pot icon, 2s branded intro |
| **Catalog** | Gallery of 4 clay products (Curd Pot, Surahi, Handi, Diya) |
| **Story Card** | Loading spinner → beautiful 1080×1620 canvas card |
| **Meet the Maker** | Editable artisan name/phone, heritage bio, trust seals |

---

## 🧠 How AI Card Generation Works

1. Potter taps **"Create Story Card"** on a product
2. `CardPreviewActivity` opens immediately in **loading state**
3. In parallel, `CatalogFragment` calls the **Gemini 1.5 Flash API**:
   - Prompt: *"Generate 3 short health/heritage benefits for [product]"*
   - Falls back to static benefits if no API key or network error
4. `CardGenerator` downloads the product image and **draws a 1080×1620 PNG**:
   - Product photo with gradient fade
   - Terracotta border frame
   - Product name (Serif)
   - 3 benefit lines with ❶❷❸ markers
   - Footer with artisan name + phone
5. Card is delivered to `CardPreviewActivity` → displayed instantly
6. Potter taps **Share on WhatsApp** → image + text sent directly

---

## 📋 Key Technical Concepts (For Students)

### Android Canvas API (`CardGenerator.java`)
```java
Bitmap card = Bitmap.createBitmap(1080, 1620, Bitmap.Config.ARGB_8888);
Canvas canvas = new Canvas(card);
// Draw background, image, text layers...
canvas.drawBitmap(productBitmap, 0, 0, null);
canvas.drawText("Product Name", x, y, paint);
```

### WhatsApp Share Intent (`CardPreviewActivity.java`)
```java
Intent shareIntent = new Intent(Intent.ACTION_SEND);
shareIntent.setType("image/*");
shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);  // FileProvider URI
shareIntent.setPackage("com.whatsapp");
startActivity(shareIntent);
```

### ViewModel for shared state (`ArtisanViewModel.java`)
```java
// Both CatalogFragment and MakerFragment share this ViewModel
ArtisanViewModel vm = new ViewModelProvider(requireActivity()).get(ArtisanViewModel.class);
```

### Retrofit + Gemini API (`GeminiApiService.java`)
```java
@POST("v1beta/models/gemini-1.5-flash:generateContent")
Call<GeminiResponse> generateContent(@Query("key") String apiKey, @Body GeminiRequest request);
```

---

## ✅ Success Criteria Checklist

- [x] **High-quality Benefit Card** — 1080×1620 PNG, Serif fonts, terracotta palette
- [x] **Artisan name + phone on card** — Editable in "Meet the Maker" tab
- [x] **Gallery UI** — Scrolling product cards with images (Unsplash photos)
- [x] **WhatsApp Share** — Direct image + text intent
- [x] **Save to Gallery** — Saves to Pictures/KumbaraKala via MediaStore API
- [x] **AI-powered benefits** — Gemini 1.5 Flash with graceful fallback
- [x] **Persistent artisan data** — SharedPreferences saves name/phone

---

## 🌿 Impact Goals

- **Handicraft Revival** — Rebranding traditional skills for health-conscious buyers
- **Eco-Friendly Living** — Promoting clay as a plastic alternative  
- **Digital Branding** — Teaching rural artisans the power of visual marketing

---

## 📦 Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| `androidx.navigation` | 2.7.6 | Fragment navigation + bottom nav |
| `com.github.bumptech.glide` | 4.16.0 | Image loading from URL |
| `com.squareup.retrofit2` | 2.9.0 | Gemini API HTTP calls |
| `com.google.android.material` | 1.11.0 | Material Design components |
| `androidx.lifecycle` | 2.7.0 | ViewModel + LiveData |

---

*Built with ❤️ for Karnataka's clay artisans. Preserving 5,000 years of heritage.*
