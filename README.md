# Laboration 3 – JPA-CRUD (gymdb)

## SQL-frågor

### 1. Pass en viss veckodag, sorterade på starttid

```sql
SELECT *
FROM workout_class
WHERE weekday = 'MONDAY'
ORDER BY start_time;
```

Svaret på frågan är inkopierat här under:

```
1,Yoga,MONDAY,18:00:00,15,1
2,Zumba,MONDAY,19:00:00,25,1
```

### 2. Pass med instruktörens namn (JOIN)

```sql
SELECT workout_class.name, workout_class.weekday, instructor.name
FROM workout_class
JOIN instructor ON workout_class.instructor_id = instructor.id;
```

Svaret på frågan är inkopierat här under:

```
Yoga,MONDAY,Henok Goitom
Zumba,MONDAY,Henok Goitom
Spinning,TUESDAY,Henok Goitom
Yoga,WEDNESDAY,Henok Goitom
```

### 3. Antal pass per instruktör (GROUP BY)

```sql
SELECT instructor.name, COUNT(workout_class.id)
FROM instructor
LEFT JOIN workout_class ON workout_class.instructor_id = instructor.id
GROUP BY instructor.name;
```

Svaret på frågan är inkopierat här under:

```
Henok Goitom,4
John Guidetti,0
```

### 4. Instruktörer utan pass (subfråga)

```sql
SELECT name
FROM instructor
WHERE id NOT IN (SELECT instructor_id FROM workout_class);
```

Svaret på frågan är inkopierat här under:

```
John Guidetti
```
