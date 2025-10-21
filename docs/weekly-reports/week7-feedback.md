# Instructor Feedback

:thought_balloon: Dr. Yiji reviewed the main branch.
It is very likely that your team has a ton of work in the feature branches.
So don't worry if the comment below does not seem to match your actual progress.

## Progress evaluation :scroll:
- :question: Game Setup Phase is complete or near complete.
  - See Team-specific Comments below.
- :white_check_mark: Software requirements and/or design are documented. (This one is not required --- do not worry if your team doesn't have it in your repository. It is likely that you have it somewhere else.)
- :question: There is UI code in the main branch.
- :white_check_mark: Team member contribution brief check: Dr. Yiji looked at the commit history of the main branch and checked whether all the team members are contributing at least a little.
    - Also, Dr. Yiji uses the "Insights" functionality on GitHub occationally to see whether there is any red flags in terms of individual contribution. To check it yourself, go to the web page of your team's GitHub repository --> Insights tab on the top --> Contributors on the left. Please note that Dr. Yiji doesn't believe in "more # lines of code always means more contribution". But "no or very very few # lines of code" normally indicates something.
- :white_check_mark: The commit messages are well written. (Again, Dr. Yiji looked at the commit history of the main branch.)

## Comments :speech_balloon:
### General Comments to All Teams
1. Project Week 7 Checklist is available on Canvas. Please check it before the end of Week 7.
2. To clarify: if dependency injection makes SpotBugs reports error about mutability, you can make a "package private" constructor for dependency injection, and use that constructor in the tests.
### Team-specific Comments
1. :heavy_exclamation_mark: :heavy_exclamation_mark: :heavy_exclamation_mark: :heavy_exclamation_mark: :heavy_exclamation_mark: The current main branch shows violation of TDD process --- because there is production code (src/main) but NO test code (src/test). If your team doesn't understand why this is a violation, please talk to the instructor as soon as possible. One main point of this course is about trying out TDD and understand why that process produces higher quality code. Violations in the early phase of the project is okay. But the team shall fix it as soon as possible.
2. Consider move Software-Requirement.md to folder docs/requirements.
3. Deck line 8: violates consistant naming convention. `private List<Card> deck_pile;`
4. Instantiator line 16: `	public ArrayList<Card> createCardList() {
		return new ArrayList<Card>();
	}` violates design principle mentioned by Uncle Bob. The return type should be List<Card> but not ArrayList<Card>. There is a reading quiz question about this if you want more resources to study and understand why.
5. Player line 10: violates what is mentioned in the Comments section. There should not be any commented out code in the production code.