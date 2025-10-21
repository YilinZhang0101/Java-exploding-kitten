# BVA Analysis for Deck

## Method 1: ```public void shuffleDeck()```
### Step 1-3 Results
|        | Input                  | (if more to consider for input)            | Output                                     |
|--------|------------------------|--------------------------------------------|--------------------------------------------|
| Step 1 | deck_pile (List<Card>) | deck size: 0, 1, 2, 3, ..., n              | deck_pile is reordered (side effect)       |
| Step 2 | List<Card>             | Boundary: 0 (empty), 1 (single), 2+, large | void (deck_pile is mutated)                |
| Step 3 | size = 0, 1, 2, 3      | Concrete values on size edges              | Order may change, content must remain same |


### Step 4:Test Case Design

|             | System under test               | Expected output                                                            | Implemented? |
|-------------|---------------------------------|----------------------------------------------------------------------------|--------------|
| Test Case 1 | Deck Class []                   | []                                                                         | ✅            |
| Test Case 2 | Deck Class[CardA, CardB, CardC] | [CardC, CardA, CardB]                                                      | ✅            |
| Test Case 3 | Deck Class[Card1, Card2]        | [Card1, Card2]                                                             | ✅            |
| Test Case 4 | Mock (`mockDeck`)               | Empty array `mockDeck.shuffleDeck()` is called exactly once (delegation)   | ✅            |



## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
