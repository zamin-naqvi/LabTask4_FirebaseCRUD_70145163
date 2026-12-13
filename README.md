# UOL Deadline Planner (Lab Task 4: Firebase Realtime Database CRUD)

Mobile Application Development · Lab Task No. 04
Syed Zaman Abbas Naqvi · SAP ID 70145163 · Section T

Each student signs in with their own account and keeps a private list of deadlines (assignments, quizzes,
projects, exams) in the Firebase Realtime Database under `users/<uid>/tasks`. The list is sorted by due date and
updates by itself. A task can be added, edited, marked Done and deleted (with UNDO).

## How to run

1. Put your own `google-services.json` in `app/` (it is not in this repo on purpose, see `.gitignore`).
2. Open the folder in Android Studio and press Run (Java, minSdk 28, targetSdk 37).
3. Create an account on the login screen ("New here? Create account"), then tap **Add Task**.

Libraries: Firebase BoM 34.18.0 (`firebase-auth`, `firebase-database`), RecyclerView 1.3.2, Material Components 1.14.0.

## Files

| File | What it does |
|---|---|
| `LoginActivity.java`, `activity_login.xml` | Launcher. Log in (`signInWithEmailAndPassword`), create account (`createUserWithEmailAndPassword`), `setError()` checks, "Remember my email" in SharedPreferences, skips to the list if `getCurrentUser()` is not null |
| `StudyTask.java` | Model: private `id, title, course, type, dueDate, status`, empty constructor, full constructor, getters and setters |
| `AddEditActivity.java`, `activity_add_edit.xml` | One screen for Add and Edit. EditTexts, Spinner (Assignment, Quiz, Project, Exam), DatePickerDialog (`yyyy-MM-dd`), RadioGroup (Pending / Done) |
| `MainActivity.java`, `activity_main.xml` | Live list with `orderByChild("dueDate")` + `addValueEventListener()`, ProgressBar, delete dialog, Snackbar UNDO, Log out |
| `TaskAdapter.java`, `item_task.xml` | RecyclerView adapter with a static inner ViewHolder; click and long-click set once in the ViewHolder with `getBindingAdapterPosition()` |
| `Insets.java` | Keeps the bars and lists clear of the status bar and navigation bar (edge to edge) |

## The four operations (easy explanation)

All data lives under one path for the signed-in student:

```java
DatabaseReference tasksRef = FirebaseDatabase.getInstance()
        .getReference("users").child(user.getUid()).child("tasks");
```

- **Create.** `push().getKey()` makes a new unique id, then `child(id).setValue(task)` writes the whole task.
- **Read.** `orderByChild("dueDate").addValueEventListener(...)`. `onDataChange()` runs now and after every change, so the
  list clears itself, adds every child as `getValue(StudyTask.class)` and calls `notifyDataSetChanged()`. Dates are saved as
  `yyyy-MM-dd` text, so sorting the text also sorts the dates. The listener is removed in `onDestroy()`.
- **Update.** The card's id goes to the edit screen with `putExtra("TASK_ID", id)`. The screen reads the task once, fills the
  fields, and on Save calls `child(id).updateChildren(map)` with only the fields that changed. No `push()`, so the same card
  changes in place.
- **Delete.** Long-press, confirm in the dialog, `child(id).removeValue()`. The Snackbar's UNDO calls
  `child(id).setValue(task)` with the same id, so the task comes back exactly as it was.

## Database rules

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid === $uid",
        ".write": "auth != null && auth.uid === $uid"
      }
    }
  }
}
```

`$uid` matches any key under `users`. A request is allowed only when someone is signed in and their uid is the same as that
key, so a student can only read and write their own node.

## Quick viva answers

- *Why push()?* It makes a unique, time-ordered id on the phone, so two tasks never overwrite each other.
- *Why updateChildren() and not setValue() for edit?* setValue() replaces the whole node; updateChildren() changes only the
  given fields and leaves the rest.
- *Why addValueEventListener()?* It keeps listening, so the list updates by itself when the data changes in the app, on another
  phone or in the Console. `addListenerForSingleValueEvent()` (used to fill the edit form) reads only once.
- *Why remove the listener in onDestroy()?* Otherwise it keeps running and holds the Activity in memory.
- *Why getBindingAdapterPosition()?* The position can change after the list updates; this gives the current one.
