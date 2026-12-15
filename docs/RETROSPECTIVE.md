# Retrospective

**Project:** Caluni
**Date:** December 11th, 2026

## Weakness Identified

As a team we struggled with planning and ordering task. We identified our main weakness after iteration 2.

**How it showed up:** In all 3 iterations we had issues with "dependency chains" where someone who had time to work on their portion was blocked by someone else's unfinished task. This was not an issue of not completing our work, it was a misunderstanding of how our work depended on the work of our group mates. We also planned for too many features which caused confusion about which were priorities once we realized we wouldn't be able to finish everything.

**Why it mattered:** This cause us to stall out for the majority of the iteration and have to cram to complete the work near the end of the sprints. This affected things like testing and documentation indirectly because we spent so much time near the end of the iteration getting the application to work at all.

**Root cause:** This happened for a few reasons, but they all boil down to communication. We did not meet as much as we should have, and we didn't concretely state the dependencies at play. As the iterations went on we figured out what our work depended on, but by that point it was generally too late. In addition, we had overly ambitious expectations for our ability to complete features.

## Corrective Actions Taken

The corrective actions we took (mostly in iteration 3) were to strictly prioritize features and explicitly state which tasks depended on others.

1. **Action 1:** Cut feature list down to only what is absolutely necessary for the application to fulfill its purpose. We reduced the features for iteration 3 to:
   - Menu bar
   - add course sections to calendar
   - remove course sections from calendar
   - solidify testing + documentation

_This was enough work, but we had a couple of things ready to add in case we had some spare time._

2. **Action 2:** Used provided class time to discuss possible dependency chain issues and plan when everyone would do their portion of the work.

After doing a mini retrospective for iteration 2 and cutting our feature list, we identified this dependency chain issue and used the remaining class time we were given to plan iteration 3 to think about how to resolve it.

We ended up deciding that UI and tests should be finished early because they are extremely helpful for writing the logic/persistence. The members in charge of UI/testing prioritized finishing their portions earlier so that those doing the logic would have an easier time writing their code.

## Measurable Evidence of Improvement

```mermaid
xychart-beta
    title "Velocity: Committed vs Completed"
    x-axis [S1, S2, S3]
    y-axis "Hours" 0 --> 200
    bar [139, 165, 100]
    bar [105, 114, 95]
```

As you can see by the velocity chart above, there is measurable improvement in our ability to realistically plan for the work we are doing for an iteration (especially from iteration 2 to 3). Another sign of improvement is the fact that this document is being written as we wrap up our iteration on Thursday, December 10th, which is a much larger margin compared to previous iterations. For both iterations 1 and 2 we submitted with around 3 minutes to spare before the deadline.

## Conclusion & Next Steps

In summary, although we had some problems with planning through the early portions of this project, we made great improvement in our communication and time management which allowed us to finish strong for iteration 3.

:)
