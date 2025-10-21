# BVA Analysis for CLASS-NAME

## Method 1: ```public playSeeTheFuture()```
### Step 1-3 Results
|        | Input                  | (if more to consider for input)                            | Output                                                         |
|--------|------------------------|------------------------------------------------------------|----------------------------------------------------------------|
| Step 1 | playerIndex            | deck size (0, 1, 2, 5), player has SEE_THE_FUTURE card     | list of top 1~2 CardType from deck; card removed from player   |
| Step 2 | playerIndex ∈ [0, N-1] | deck size ≥ 0, player hand contains SEE_THE_FUTURE         | revealed card types, side effect: player loses SEE_THE_FUTURE  | 
| Step 3 | 0                      | deck size = 0, 1, 2, 5                                     | return 0, 1, or 2 cards; card removed from hand                |
### Step 4:

|                | System under test                                       | Expected output                             | Implemented?    |
|----------------|---------------------------------------------------------|---------------------------------------------|-----------------|
| Test Case 1    | deck size = 0, player has SEE_THE_FUTURE, index = 0     | return empty list, player loses card        | ✅ Yes           |
| Test Case 2    | deck size = 1, deck = [ATTACK], player index = 0        | return [ATTACK], player loses card          | ✅ Yes           |
| Test Case 3    | deck size = 2, deck = [SKIP, SHUFFLE], player index = 0 | return [SHUFFLE, SKIP], player loses card   | ✅ Yes           |
| Test Case 4    | deck size = 5, top2 = [NOPE, ATTACK], player index = 0  | return [NOPE, ATTACK], player loses card    | ✅ Yes           |




## Recall the 4 steps of BVA
### Step 1: Describe the input and output in terms of the domain.
### Step 2: Choose the data type for the input and the output from the BVA Catalog.
### Step 3: Select concrete values along the edges for the input and the output.
### Step 4: Determine the test cases using either all-combination or each-choice strategy.
