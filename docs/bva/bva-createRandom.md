# BVA Analysis for Instantiator
##Method 1: public Random createRandom()
### Step 1-3 Results
|        | Input | (if more to consider for input)                | Output                                              |
| ------ | ----- | ---------------------------------------------- | --------------------------------------------------- |
| Step 1 | None  | No parameters                                  | A `Random` object (specifically `SecureRandom`)     |
| Step 2 | N/A   | No inputs → constant method                    | Output: Object (class) boundary → null vs. instance |
| Step 3 | N/A   | Consider mutation replacing return with `null` | Expect non-null instance of `SecureRandom`          |

### Step 4:
##### All-combination or each-choice: each-choice
|             | System under test                          | Expected output                       | Implemented?                |
| ----------- | ------------------------------------------ | ------------------------------------- |-----------------------------|
| Test Case 1 | `createRandom()`                           | Not null                              | ✅ Yes                       |
| Test Case 2 | `createRandom()`                           | Is instance of `SecureRandom`         | ✅ Yes                       |

