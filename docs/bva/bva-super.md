# BVA Analysis for Game

## Method 1: ```public CardType playSuper(int playerIndex, int cardIndex)```

### Step 1-3 Results

|        | Input1: playerIndex          | Input2: cardIndex (in allowed list) | Output                                     |
|--------|------------------------------|-------------------------------------|--------------------------------------------|
| Step 1 | An index for playerIndex     | An index for cardIndex              | CardType mimicked, or Exception            |
| Step 2 | Interval [0, numOfPlayers-1] | Interval [0, allowedTypes.size()-1] | CardType, or UnsupportedOperationException |
| Step 3 | [0, 3]: -1, 0, 3, 4          | [0, 7]: -1, 0, 7, 8                 | CardType, or UnsupportedOperationException |

### Step 4:
##### All-combination or each-choice: YOUR-DECISION

|             | System under test                  | Expected output                                       | Implemented? |
|-------------|------------------------------------|-------------------------------------------------------|--------------|
| Test Case 1 | Input1: -1, cardIndex 0, has SUPER | UnsupportedOperationException (invalid player index)  | :x:          |
| Test Case 2 | Input1: 4, cardIndex 1, has SUPER  | UnsupportedOperationException (invalid player index)  | :x:          |
| Test Case 3 | Input1: 0, cardIndex -1, has SUPER | UnsupportedOperationException (invalid card index)    | :x:          |
| Test Case 4 | Input1: 1, cardIndex 8, has SUPER  | UnsupportedOperationException (invalid card index)    | :x:          |
| Test Case 5 | Input1: 2, cardIndex 0, no SUPER   | UnsupportedOperationException (no Super card in hand) | :x:          |
| Test Case 6 | Input1: 3, cardIndex 0, has SUPER  | CardType.SHUFFLE (8 different cards)                  | :x:          |

## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.