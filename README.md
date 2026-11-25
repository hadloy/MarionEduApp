
# Maths Adventure

### CP5307 – Mobile Application Development | Assignment 3
**James Cook University, Brisbane**

Maths Adventure is an educational Android application developed in Kotlin using Jetpack Compose and Material Design 3.

Designed for primary school students, the app encourages mathematical reasoning, problem-solving and independent learning through interactive puzzles.

Players can complete three difficulty levels, track their progress and receive immediate feedback in a colourful, child-friendly environment.

The application also demonstrates modern Android architecture, local and cloud databases, API integration, background processing and ethical design principles.

---

## 1. Application Screenshots

All screenshots below were captured from the running Android application.

### Welcome and Player Selection

Players begin by entering a name or nickname. Input validation prevents empty usernames, while the app encourages the use of nicknames for privacy.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/landing_light.png" width="280" alt="Landing screen in light mode"> | <img src="screenshots/landing_dark.png" width="280" alt="Landing screen in dark mode"> |

### Home and Difficulty Selection

Players can select Easy, Medium or Hard. Each level offers ten maths questions, with one point awarded per correct answer.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/home_light.png" width="280" alt="Home screen in light mode"> | <img src="screenshots/home_dark.png" width="280" alt="Home screen in dark mode"> |

### Interactive Mathematical Puzzles

Maths Adventure includes three types of educational challenges:

**1. Image-based puzzles**

Students identify numerical relationships between illustrated objects.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/game_image_puzzle_light.png" width="280" alt="Image maths puzzle in light mode"> | <img src="screenshots/game_image_puzzle_dark.png" width="280" alt="Image maths puzzle in dark mode"> |

**2. Number pyramids**

Students calculate missing numbers using relationships between the values in each row.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/game_number_pyramid_light.png" width="280" alt="Number pyramid in light mode"> | <img src="screenshots/game_number_pyramid_dark.png" width="280" alt="Number pyramid in dark mode"> |

**3. Arithmetic calculations**

Students practise addition, subtraction, multiplication and division.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/game_calculation_light.png" width="280" alt="Arithmetic challenge in light mode"> | <img src="screenshots/game_calculation_dark.png" width="280" alt="Arithmetic challenge in dark mode"> |

### Answer Validation and Feedback

Players select one of four possible answers.

The app prevents submission without a selected answer, checks correctness and displays supportive feedback.

Incorrect answers reveal the correct solution without penalising the player.

<img src="screenshots/game_wrong_answer_dark.png" width="280" alt="Incorrect answer feedback displaying the correct solution">

### Scoreboard and Learning Statistics

Completed games are stored using Room and synchronised to Firebase.

The scoreboard displays the player's nickname, difficulty level, score, duration and date.

Players can filter records by level and select sorting options.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/scoreboard_light.png" width="280" alt="Scoreboard in light mode"> | <img src="screenshots/scoreboard_dark.png" width="280" alt="Scoreboard in dark mode"> |

### Settings and Personalisation

Players can customise the app through:

- Light and dark themes
- Background music controls
- Sound-effect controls
- Learning-progress summaries
- Score deletion
- Expandable Privacy & Data information

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/settings_light.png" width="280" alt="Settings in light mode"> | <img src="screenshots/settings_dark.png" width="280" alt="Settings in dark mode"> |

### Learning Progress

The optional Learning Progress feature provides weekly summaries of completed rounds and average scores by difficulty.

Users can enable or disable this feature.

| Light Mode | Dark Mode |
|:---:|:---:|
| <img src="screenshots/learning_progress_light.png" width="280" alt="Learning progress in light mode"> | <img src="screenshots/learning_progress_dark.png" width="280" alt="Learning progress in dark mode"> |

### Safety and User Control

The app incorporates confirmation dialogs to prevent accidental data loss or unwanted gameplay resets.

Examples include:

- Confirming score deletion
- Confirming level restart
- Confirming exit from an unfinished game
- Pausing gameplay without losing current progress

| Score Deletion | Level Restart |
|:---:|:---:|
| <img src="screenshots/settings_delete_confirmation_light.png" width="280" alt="Delete scores confirmation"> | <img src="screenshots/game_restart_confirmation_light.png" width="280" alt="Restart level confirmation"> |

---

## 2. Core Features

### Three Difficulty Levels

The application provides three progressively challenging levels:

- **Easy:** Introductory mathematical reasoning
- **Medium:** Intermediate mathematical challenges
- **Hard:** More advanced calculations and problems

Each level contains ten questions:

- 3 image-based puzzles
- 3 dynamically generated number pyramids
- 4 arithmetic calculations

Questions are shuffled for each session.

### Gameplay

The Game screen includes:

- Four multiple-choice answer buttons
- Input validation
- Immediate answer feedback
- Score tracking
- Question progress indicator
- Timer
- Pause and resume functionality
- Restart and exit confirmation
- Final results screen

Each correct answer awards one point, with a maximum score of ten per level.

### Responsive Design

The interface supports both portrait and landscape orientations.

In portrait mode, the puzzle and answers are displayed vertically.

In landscape mode, the puzzle and answers are arranged side by side to maximise available screen space and avoid scrolling during active gameplay.

The ViewModel maintains game state during configuration changes, including screen rotation.

### User Statistics

Completed results are stored locally using Room.

Each record includes:

- Username
- Difficulty level
- Score
- Duration
- Completion date

Scores remain available after closing and reopening the application.

---

## 3. Technical Architecture

Maths Adventure uses modern Android architecture to separate responsibilities and improve maintainability.

### Kotlin and Jetpack Compose

Kotlin is used for application development, while Jetpack Compose provides a declarative user interface.

Material Design 3 components support consistent styling, accessibility and interaction patterns.

### MVVM Architecture

The Model-View-ViewModel pattern separates the interface from game logic and data management.

ViewModels manage game state and expose observable information using StateFlow.

Lifecycle-aware state collection allows the interface to react to updates without directly managing repository operations.

### Repository Pattern

Repositories manage the application's data operations and business logic.

Responsibilities include:

- Puzzle generation
- Mathematical calculations
- Remote API requests
- Local data persistence
- Score retrieval
- Cloud synchronisation

### Dependency Injection

Koin is used to provide repositories, ViewModels and other dependencies.

Dependency injection reduces coupling and supports testing and maintainability.

### Navigation Compose

Navigation Compose manages transitions between:

- Landing
- Home
- Game
- Scores
- Settings
- Learning Progress

The navigation implementation manages the back stack to avoid unnecessary duplicate screens.

---

## 4. External API Integration

Retrofit is used to retrieve mathematical questions from the MyMathKid API.

The application processes the returned data and incorporates suitable questions into its puzzle sessions.

Local question-generation logic provides a fallback when the API is unavailable or cannot provide an appropriate question.

This supports continued gameplay without an internet connection.

---

## 5. Room Database

Room provides persistent local storage for scores and learning statistics.

The implementation uses database entities, Data Access Objects (DAOs) and repositories.

Local persistence supports:

- Saving completed scores
- Displaying score history
- Retrieving learning statistics
- Deleting saved results
- Offline availability

The database implementation separates persistence logic from the user interface.

---

## 6. Firebase Cloud Synchronisation

Firebase Authentication and Cloud Firestore provide cloud synchronisation for completed scores.

The application uses Firebase Anonymous Authentication.

Users do not need to provide an email address, password or personal account to authenticate.

Score records are associated with an anonymous Firebase user identifier.

Cloud synchronisation supports:

- Uploading completed results
- Synchronising score records
- Removing deleted score records
- Resuming synchronisation when connectivity is available

### Privacy Considerations

Anonymous authentication reduces the need to collect account credentials, but it does not guarantee complete anonymity.

Cloud records contain player nicknames and learning results.

Users are encouraged to enter nicknames rather than real names.

Cloud synchronisation currently occurs automatically. Introducing explicit opt-in controls would be a future privacy improvement.

---

## 7. WorkManager and Background Processing

WorkManager is used for background tasks aligned with the app's educational purpose.

### Score Synchronisation

Score synchronisation uses WorkManager with network constraints.

This allows the application to perform synchronisation when an internet connection is available.

### Weekly Learning Progress

A separate background worker supports optional weekly learning-progress summaries.

The feature provides:

- Completed-round statistics
- Average scores by difficulty
- Weekly progress summaries
- User-controlled activation and deactivation

WorkManager provides lifecycle-independent background execution while respecting Android's background processing restrictions.

---

## 8. Ethical and Professional Design

Ethical principles informed the design and implementation of Maths Adventure.

### Privacy and Data Minimisation

Players are encouraged to use nicknames.

The app does not require email or password registration.

Local storage supports offline functionality.

### Transparency

An expandable Privacy & Data section explains:

- Which information is stored
- How cloud synchronisation works
- The use of Firebase Anonymous Authentication
- How results can be deleted
- How optional progress summaries operate

### User Autonomy

Players can:

- Enable or disable audio
- Select their preferred theme
- Pause and resume gameplay
- Restart or exit a level
- Delete saved results
- Disable optional learning-progress summaries

### Safety

Confirmation dialogs reduce accidental data loss.

Input validation prevents invalid usernames and unanswered question submissions.

### Age-Appropriate Interaction

The interface provides:

- Clear instructions
- Large answer buttons
- Visual mathematical puzzles
- Supportive feedback
- Consistent navigation
- Light and dark colour themes

The app avoids compulsory daily streaks, advertising and public competitive leaderboards.

### Android Permissions

The application uses the INTERNET permission for remote mathematical content and cloud synchronisation.

Internet access is a normal Android permission and does not require runtime permission approval.

The application does not require sensitive permissions such as location, camera or contacts.

Avoiding unnecessary permissions supports data minimisation and responsible mobile development.

---

## 9. Testing and Verification

Testing was performed through automated tests and manual verification.

### Unit Tests

The project includes tests covering:

- Mathematical logic
- Puzzle generation
- Difficulty-level behaviour
- Answer-option generation
- Repository operations
- API fallback
- ViewModel behaviour
- Database operations

### Android Instrumented Tests

Instrumented tests cover Android-dependent behaviour, including navigation, screen interactions and rotation.

### Running Tests

Run local unit tests:

    ./gradlew :app:testDebugUnitTest

Run instrumented tests with an emulator or connected device:

    ./gradlew :app:connectedDebugAndroidTest

Both commands completed successfully during development.

### Manual Verification

Manual testing confirmed:

- Ten questions per difficulty level
- Correct score calculation
- Prevention of repeated submissions
- Timer pause and resume
- Preservation of game state during rotation
- Score persistence after restarting the app
- Firebase synchronisation and deletion
- WorkManager progress functionality
- Sound and theme persistence
- Input validation
- Back-stack navigation
- Delete confirmation
- Light and dark theme readability
- Portrait and landscape functionality

---

## 10. Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| Jetpack Compose | User interface |
| Material Design 3 | Design system |
| Navigation Compose | Screen navigation |
| ViewModel | State management |
| StateFlow | Reactive state updates |
| Repository Pattern | Separation of concerns |
| Koin | Dependency injection |
| Retrofit | Remote API communication |
| Gson | JSON processing |
| Room | Local database |
| Firebase Authentication | Anonymous authentication |
| Cloud Firestore | Cloud score storage |
| WorkManager | Background tasks |
| JUnit | Unit testing |
| AndroidX Test | Instrumented testing |

---

## 11. Installation and Execution

### Requirements

- Android Studio
- Android SDK
- Android emulator or physical Android device
- Minimum Android API level 26

### Installation

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronise.
4. Configure Firebase using your own Firebase project and valid `google-services.json`.
5. Enable Firebase Anonymous Authentication.
6. Configure Cloud Firestore with appropriate access rules.
7. Start an Android emulator or connect an Android device.
8. Build and run the application.

### Build Command

    ./gradlew :app:assembleDebug

An internet connection is needed for online API requests and cloud synchronisation.

Local gameplay and saved score records remain available offline.

---

## 12. Project Organisation

The application separates responsibilities across packages including:

- `screen/` – application screens
- `ui/components/` – reusable Compose components
- `ui/theme/` – application colours and typography
- `viewModel/` – gameplay and UI state
- `data/model/` – data models
- `data/repository/` – repositories and business logic
- `data/remote/` – API communication
- `data/cloud/` – Firebase integration
- `database/` – Room database components
- `background/` – WorkManager workers and scheduling
- `di/` – Koin dependency injection

---

## 13. Future Improvements

Potential future enhancements include:

- Explicit opt-in controls for cloud synchronisation
- Further TalkBack and accessibility testing
- Additional puzzle categories
- More detailed learning analytics
- Improved support for large font sizes
- Additional automated UI tests

---

## 14. Academic Context and AI Acknowledgement

Maths Adventure was developed for CP5307 Mobile Application Development, Assessment 3, at James Cook University Brisbane.

The project demonstrates Android development using Kotlin, Jetpack Compose, modern application architecture, API integration, database programming, background processing and testing.

Generative AI tools were used to assist with development guidance, code drafting, debugging and review.

The use of generative AI is acknowledged in the separate Declaration of AI-Generated Material submitted with the assessment.

The accompanying self-reflection follows Gibbs' Reflective Cycle and evaluates the project's technical challenges, professional decisions and ethical considerations.
