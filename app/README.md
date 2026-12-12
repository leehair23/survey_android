# Survey Android Project

```
kotline_pr
├─ .idea
│  ├─ AndroidProjectSystem.xml
│  ├─ compiler.xml
│  ├─ deploymentTargetSelector.xml
│  ├─ gradle.xml
│  ├─ inspectionProfiles
│  │  └─ Project_Default.xml
│  ├─ markdown.xml
│  ├─ misc.xml
│  ├─ runConfigurations.xml
│  └─ vcs.xml
├─ .kotlin
│  └─ sessions
├─ app
│  ├─ README.md
│  └─ src
│     ├─ androidTest
│     │  └─ java
│     │     └─ com
│     │        └─ example
│     │           └─ kotline_pr
│     │              └─ ExampleInstrumentedTest.kt
│     ├─ main
│     │  ├─ AndroidManifest.xml
│     │  ├─ java
│     │  │  └─ com
│     │  │     └─ example
│     │  │        └─ kotline_pr
│     │  │           ├─ AppApplication.kt
│     │  │           ├─ data_access
│     │  │           │  ├─ local
│     │  │           │  │  ├─ AppDatabaseRoom.kt
│     │  │           │  │  ├─ dao
│     │  │           │  │  │  ├─ OptionDao.kt
│     │  │           │  │  │  ├─ QuestionDao.kt
│     │  │           │  │  │  └─ SurveyDao.kt
│     │  │           │  │  ├─ OptionEntity.kt
│     │  │           │  │  ├─ QuestionEntity.kt
│     │  │           │  │  ├─ SurveyEntity.kt
│     │  │           │  │  └─ TokenManager.kt
│     │  │           │  ├─ mapper
│     │  │           │  │  └─ CommonMapper.kt
│     │  │           │  ├─ remote
│     │  │           │  │  ├─ api
│     │  │           │  │  │  ├─ AuthApi.kt
│     │  │           │  │  │  ├─ SurveyApi.kt
│     │  │           │  │  │  └─ UserApi.kt
│     │  │           │  │  ├─ ApiErrorParser.kt
│     │  │           │  │  ├─ ApiRoutes.kt
│     │  │           │  │  ├─ AuthAuthenticator.kt
│     │  │           │  │  ├─ dto
│     │  │           │  │  │  ├─ AuthResponse.kt
│     │  │           │  │  │  ├─ BaseResponse.kt
│     │  │           │  │  │  ├─ ErrorResponseDto.kt
│     │  │           │  │  │  ├─ RoleDto.kt
│     │  │           │  │  │  ├─ SignInRequestDto.kt
│     │  │           │  │  │  ├─ SignUpRequestDto.kt
│     │  │           │  │  │  ├─ SurveyCreateRequestDto.kt
│     │  │           │  │  │  ├─ SurveyDto.kt
│     │  │           │  │  │  ├─ UpdateProfileRequestDto.kt
│     │  │           │  │  │  ├─ UserDto.kt
│     │  │           │  │  │  ├─ VoteRequestDto.kt
│     │  │           │  │  │  └─ VoteResponseDto.kt
│     │  │           │  │  ├─ JwtDecoder.kt
│     │  │           │  │  └─ NetworkModule.kt
│     │  │           │  └─ repository
│     │  │           │     ├─ OptionRepositoryImpl.kt
│     │  │           │     ├─ QuestionRepositoryImpl.kt
│     │  │           │     └─ SurveyRepositoryImpl.kt
│     │  │           ├─ di
│     │  │           │  ├─ DatabaseModule.kt
│     │  │           │  └─ RepositoryModule.kt
│     │  │           ├─ domain
│     │  │           │  ├─ model
│     │  │           │  │  ├─ QuestionType.kt
│     │  │           │  │  ├─ SurveyStatus.kt
│     │  │           │  │  └─ UserRole.kt
│     │  │           │  ├─ repository
│     │  │           │  │  ├─ OptionRepository.kt
│     │  │           │  │  ├─ QuestionRepository.kt
│     │  │           │  │  └─ SurveyRepository.kt
│     │  │           │  └─ usecase
│     │  │           ├─ global
│     │  │           │  └─ EventManager.kt
│     │  │           ├─ MainActivity.kt
│     │  │           └─ ui
│     │  │              ├─ auth
│     │  │              │  ├─ sign_in
│     │  │              │  │  ├─ SignInScreen.kt
│     │  │              │  │  ├─ SignInUiState.kt
│     │  │              │  │  └─ SignInViewModel.kt
│     │  │              │  └─ sign_up
│     │  │              │     ├─ SignUpScreen.kt
│     │  │              │     ├─ SignUpUiState.kt
│     │  │              │     └─ SignUpViewModel.kt
│     │  │              ├─ components
│     │  │              │  ├─ not_found
│     │  │              │  │  └─ NotFoundScreen.kt
│     │  │              │  └─ splash_screen
│     │  │              │     ├─ SplashScreen.kt
│     │  │              │     └─ SplashViewModel.kt
│     │  │              ├─ navigation
│     │  │              │  └─ Routes.kt
│     │  │              ├─ profiles
│     │  │              │  ├─ components
│     │  │              │  │  └─ ProfileRow.kt
│     │  │              │  ├─ profile
│     │  │              │  │  ├─ ProfileScreen.kt
│     │  │              │  │  ├─ ProfileUiState.kt
│     │  │              │  │  └─ ProfileViewModel.kt
│     │  │              │  └─ update
│     │  │              │     ├─ ProfileUpdateScreen.kt
│     │  │              │     ├─ ProfileUpdateUiState.kt
│     │  │              │     └─ ProfileUpdateViewModel.kt
│     │  │              ├─ survey
│     │  │              │  ├─ components
│     │  │              │  │  ├─ QuestionDetailCard.kt
│     │  │              │  │  ├─ QuestionFormCard.kt
│     │  │              │  │  └─ SurveyTableRow.kt
│     │  │              │  ├─ creation
│     │  │              │  │  ├─ SurveyCreateScreen.kt
│     │  │              │  │  ├─ SurveyCreateUiState.kt
│     │  │              │  │  └─ SurveyCreateViewModel.kt
│     │  │              │  ├─ detail
│     │  │              │  │  ├─ SurveyDetailScreen.kt
│     │  │              │  │  ├─ SurveyDetailUiState.kt
│     │  │              │  │  └─ SurveyDetailViewModel.kt
│     │  │              │  ├─ list
│     │  │              │  │  ├─ SurveyListScreen.kt
│     │  │              │  │  ├─ SurveyListUiState.kt
│     │  │              │  │  └─ SurveyListViewModel.kt
│     │  │              │  └─ update
│     │  │              │     ├─ SurveyUpdateScreen.kt
│     │  │              │     ├─ SurveyUpdateUiState.kt
│     │  │              │     └─ SurveyUpdateViewModel.kt
│     │  │              └─ theme
│     │  │                 ├─ Color.kt
│     │  │                 ├─ Theme.kt
│     │  │                 └─ Type.kt
│     │  ├─ keepRules
│     │  │  └─ rules.keep
│     │  └─ res
│     │     ├─ drawable
│     │     │  ├─ ic_launcher_background.xml
│     │     │  └─ ic_launcher_foreground.xml
│     │     ├─ mipmap-anydpi
│     │     │  ├─ ic_launcher.xml
│     │     │  └─ ic_launcher_round.xml
│     │     ├─ mipmap-hdpi
│     │     │  ├─ ic_launcher.webp
│     │     │  └─ ic_launcher_round.webp
│     │     ├─ mipmap-mdpi
│     │     │  ├─ ic_launcher.webp
│     │     │  └─ ic_launcher_round.webp
│     │     ├─ mipmap-xhdpi
│     │     │  ├─ ic_launcher.webp
│     │     │  └─ ic_launcher_round.webp
│     │     ├─ mipmap-xxhdpi
│     │     │  ├─ ic_launcher.webp
│     │     │  └─ ic_launcher_round.webp
│     │     ├─ mipmap-xxxhdpi
│     │     │  ├─ ic_launcher.webp
│     │     │  └─ ic_launcher_round.webp
│     │     ├─ values
│     │     │  ├─ colors.xml
│     │     │  ├─ strings.xml
│     │     │  └─ themes.xml
│     │     └─ xml
│     │        ├─ backup_rules.xml
│     │        └─ data_extraction_rules.xml
│     └─ test
│        └─ java
│           └─ com
│              └─ example
│                 └─ kotline_pr
│                    └─ ExampleUnitTest.kt
├─ gradle
│  ├─ gradle-daemon-jvm.properties
│  ├─ libs.versions.toml
│  └─ wrapper
│     ├─ gradle-wrapper.jar
│     └─ gradle-wrapper.properties
├─ gradle.properties
├─ gradlew
└─ gradlew.bat

```
