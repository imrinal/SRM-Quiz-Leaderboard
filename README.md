# Quiz Leaderboard System — Java Qualifier

## Project Overview

This application integrates with a quiz validator API to fetch participant scores across multiple rounds. It handles data consistency issues common in distributed systems by implementing a deduplication layer.

## Key Features

- **Polling Logic:** Executes 10 sequential API polls with a mandatory 5-second delay (`Thread.sleep`) to comply with rate-limiting requirements.
- **Deduplication Layer:** Uses a `HashSet<String>` with a composite key of `roundId + participant`. This ensures that if the same score data is received in multiple polls, it is only counted once.
- **Data Aggregation:** Utilizes a `HashMap` to aggregate unique scores per participant.
- **Leaderboard Generation:** Sorts results in descending order by total score before submission.

## Tech Stack

- **Language:** Java 24 (Compatible with Java 11+)
- **Libraries:** Native Java HTTP Client (No external dependencies for maximum portability).

## How to Run

1. Navigate to `src/main/java`.
2. Compile: `javac com/srm/QuizSystem.java`
3. Run: `java com.srm.QuizSystem`
