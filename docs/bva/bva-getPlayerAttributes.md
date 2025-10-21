# BVA Analysis for CLASS-NAME

## Method 1: ```public game_Setup()``
## Method 2: public String getPlayerName()`
### Step 1-3 Results
|        | Input                    | (if more to consider for input)  | Output                     |
| ------ | ------------------------ | -------------------------------- | -------------------------- |
| Step 1 | `playerID`, `playerName` | `playerID = 7`, `name = "Alice"` | `7`, `"Alice"`             |
| Step 2 | `int`, `String`          | Domain: integer, non-null String | Integer ID, Name as String |
| Step 3 | `7`, `"Alice"`           |                                  | `7`, `"Alice"`             |

### Step 4:
##### All-combination or each-choice: each-choice

|             | System under test                               | Expected output   | Implemented? |
| ----------- | ----------------------------------------------- | ----------------- | ------------ |
| Test Case 1 | `new Player(7, "Alice")` then `getPlayerID()`   | returns `7`       | ✅            |
| Test Case 2 | `new Player(7, "Alice")` then `getPlayerName()` | returns `"Alice"` | ✅            |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
