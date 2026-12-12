com.example.kotline_pr/
│
├── MainActivity.kt
├── AppApplication.kt          # (If you need to initialize Hilt or other libraries)
│
├── data/                      # DATA LAYER (Data Access, Networking, Persistence)
│   ├── remote/                # Retrofit APIs, DTOs
│   ├── local/                 # Room DAOs, Entities, DataStore
│   ├── repository/            # Repository implementations (Coordinates remote & local)
│   └── mapper/                # Functions to map DTOs/Entities to Domain models
│
├── domain/                    # DOMAIN LAYER (Pure Kotlin - No Android dependencies)
│   ├── model/                 # Business models (User, Survey, Question, etc.)
│   ├── repository/            # Repository *interfaces* (Contracts for the data layer)
│   └── usecase/               # Business logic (e.g., LoginUseCase, SubmitSurveyUseCase)
│
├── ui/                        # UI LAYER (Rendering and UI logic)
│   ├── theme/                 # Color.kt, Theme.kt, Type.kt
│   │
│   ├── components/            # DESIGN SYSTEM (Reusable UI Components)
│   │   ├── inputs/            # CustomTextField.kt, PasswordInput.kt
│   │   ├── selection/         # CustomCheckbox.kt, CustomRadioButton.kt
│   │   ├── buttons/           # PrimaryButton.kt, OutlinedLoadingButton.kt
│   │   └── feedback/          # LoadingIndicator.kt, ErrorBanner.kt
│   │
│   ├── auth/                  # AUTHENTICATION FEATURE
│   │   ├── LoginScreen.kt     # Compose UI
│   │   ├── LoginViewModel.kt  # State & Logic
│   │   └── LoginUiState.kt    # Data class defining UI state
│   │
│   └── survey/                # SURVEY FEATURE
│       ├── SurveyScreen.kt
│       ├── SurveyViewModel.kt
│       └── SurveyUiState.kt
│
└── di/                        # DEPENDENCY INJECTION (Hilt/Koin modules)
├── NetworkModule.kt
├── DatabaseModule.kt
└── RepositoryModule.kt