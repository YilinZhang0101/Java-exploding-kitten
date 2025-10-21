# BVA Analysis for Game

## Method 2: ```public Card drawCard()```

### Step 1–3 Results

|        | Input               | (if more to consider for input)               | Output        |
|--------|---------------------|-----------------------------------------------|---------------|
| Step 1 | Initialized Game    | Game has Deck with 1 SKIP card                | Card object   |
| Step 2 | Single Card in Deck | CardType.SKIP is only item in deckPile        | Object        |
| Step 3 | Non-empty vs empty  | Non-empty deck should return non-null         | SKIP card     |

### Step 4:
##### All-combination or each-choice: **Each-Choice**

|             | System under test             | Expected output                       | Implemented? |
|-------------|-------------------------------|---------------------------------------|--------------|
| Test Case 1 | Game with 1 SKIP card in deck | drawCard() returns non-null           | ✅ Yes        |
| Test Case 2 | Game with 1 SKIP card         | Returned card type is SKIP            | ✅ Yes        |
| Test Case 3 | Game with empty deck          | Throws UnsupportedOperationException  | ✅ Yes        |

