# Task Manager Application

A feature-rich Android Task Manager application built with Java and modern Android architecture components.

## Features

### Core Features

- ✅ **Add, Edit, and Delete Tasks** - Full CRUD operations for task management
- ✅ **Task Completion Tracking** - Mark tasks as complete/incomplete with checkboxes
- ✅ **Swipe to Delete** - Quick task removal with swipe gestures
- ✅ **Task Priorities** - Three priority levels (HIGH, MEDIUM, LOW) with color coding:
  - 🔴 HIGH - Red
  - 🟠 MEDIUM - Orange
  - 🟢 LOW - Green
- ✅ **Categories** - Organize tasks by custom categories
- ✅ **Due Dates** - Set and track task deadlines with date picker
- ✅ **Visual Feedback** - Completed tasks show with strikethrough text and reduced opacity

### Advanced Features

- 📊 **Multiple Filter Options**:
  - All Tasks
  - Active Tasks (incomplete)
  - Completed Tasks
  - Filter by Priority (High/Medium/Low)
- 💾 **Persistent Storage** - Uses Room Database for local data persistence
- 🏗️ **MVVM Architecture** - Clean separation of concerns with:
  - Model (Task entity)
  - View (Activities and Layouts)
  - ViewModel (TaskViewModel)
  - Repository Pattern (TaskRepository)
- 🔄 **LiveData Integration** - Reactive UI updates when data changes
- 🎨 **Material Design** - Modern UI with Material Components
- 📱 **Responsive Layout** - Optimized for different screen sizes

## Technical Stack

- **Language**: Java
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room Persistence Library
- **UI Components**:
  - RecyclerView for task list
  - CardView for task items
  - Material Design components
  - FloatingActionButton for adding tasks
- **Lifecycle**: LiveData and ViewModel
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36

## Project Structure

```
app/src/main/java/com/example/myapplication/
├── model/
│   └── Task.java                 # Task entity
├── database/
│   ├── TaskDao.java             # Data Access Object
│   └── TaskDatabase.java        # Room Database
├── repository/
│   └── TaskRepository.java      # Repository pattern
├── viewmodel/
│   └── TaskViewModel.java       # ViewModel for UI
├── adapter/
│   └── TaskAdapter.java         # RecyclerView adapter
└── MainActivity.java            # Main activity

app/src/main/res/
├── layout/
│   ├── activity_main.xml        # Main screen layout
│   ├── task_item.xml           # Task card layout
│   └── dialog_add_edit_task.xml # Add/Edit dialog
├── menu/
│   └── main_menu.xml           # Options menu
└── drawable/
    └── category_background.xml  # Category badge style
```

## How to Use

### Adding a Task

1. Tap the **+** (FloatingActionButton) at the bottom right
2. Enter task title (required)
3. Add description, category, and select priority
4. Choose a due date
5. Tap "Add"

### Editing a Task

1. Tap on any task in the list
2. Modify the details
3. Tap "Update"

### Completing a Task

- Tap the checkbox next to the task
- The task will show strikethrough and reduced opacity

### Deleting a Task

- **Option 1**: Swipe left or right on the task
- **Option 2**: Tap the delete icon on the task card

### Filtering Tasks

1. Tap the three-dot menu (⋮) at the top right
2. Select "Filter"
3. Choose your desired filter option

### Deleting All Tasks

1. Tap the three-dot menu (⋮)
2. Select "Delete All Tasks"
3. Confirm the action

## Building the Project

1. Open the project in Android Studio
2. Sync Gradle files
3. Run on an emulator or physical device (API 24+)

## Dependencies

- AndroidX AppCompat
- Material Design Components
- Room Database
- Lifecycle Components (LiveData, ViewModel)
- RecyclerView
- CardView
- ConstraintLayout

## Future Enhancements (Ideas)

- [ ] Add task reminders/notifications
- [ ] Search functionality
- [ ] Sort options (by date, priority, title)
- [ ] Dark mode support
- [ ] Task statistics dashboard
- [ ] Export/Import tasks
- [ ] Subtasks support
- [ ] Tags/labels system
- [ ] Cloud sync capability

## License

This project is open source and available for educational purposes.

---

**Developed with ❤️ using Android Studio**
