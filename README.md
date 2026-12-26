# Hospital Patient Priority Management System

Data Structures Individual Term Project 2026/2027 (Project 5)
Student: Abdullah Duru, ID: 1010377
GitHub: https://github.com/DURUAbdullah/hospital-triage-system

A console application that treats patients by urgency (1 = critical ... 5 = non-urgent) and then by arrival time, and compares this with a plain FIFO queue.

## Requirements
- Java 17 or newer
- algs4.jar from https://algs4.cs.princeton.edu/code/algs4.jar (put it in `lib/`)

## Run in IntelliJ IDEA
1. File > Open, choose this folder.
2. Right click `src` > Mark Directory as > Sources Root. Do the same for `test` with Test Sources Root.
3. File > Project Structure > Libraries > + > Java, choose `lib/algs4.jar`.
4. Run `hospital.Main`.

## Run from the Windows command line (in this folder)
    javac -encoding UTF-8 -cp lib\algs4.jar -d out src\hospital\*.java src\hospital\model\*.java src\hospital\service\*.java src\hospital\util\*.java src\hospital\tools\*.java test\*.java
    java -cp "out;lib\algs4.jar" hospital.Main

## Tests
Run `HospitalTest` in IntelliJ, or:

    java -cp "out;lib\algs4.jar" HospitalTest

The expected last line is `11 passed, 0 failed`.

## Data
`data/patients.csv` holds 100 simulated patients (`id,name,urgency,arrivalMinute`).
`hospital.tools.DataGenerator` creates the same file again (fixed seed 42).
At start the program replays these arrivals with one doctor (10 minutes per patient),
so some patients are already treated and the others are waiting.

## Performance test
Menu option 7, or run `hospital.tools.Benchmark`.

## Code
- `hospital.model`: Patient, UrgencyComparator
- `hospital.service`: HospitalSystem, Simulation, WaitingStats
- `hospital.util`: InsertionSort (own implementation), PatientFile
- `hospital.tools`: DataGenerator, Benchmark

Library classes from algs4: MinPQ, MaxPQ, Queue, SeparateChainingHashST.
