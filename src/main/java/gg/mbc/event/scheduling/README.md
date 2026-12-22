# Scheduling Overview

### todo: formalize below and update as requirements evolve.

Current design is for `EventManager` to handle transitions between major `EventStage`s.
Define `EventStage` as a significant time block of an event.
- Contractually, all `EventStage`s have an `update()` called in `EventManager`.
- Planned design is for `EventStage` to mandate multiple states.
  - Each state may be represented with its own class. This templating results in:
    - Encapsulating logic for both transitioning state and `update()` game loop events. Adding classes adds extra boilerplate, but simplifies state flow.
      - For instance, we can consider a complex game such as **Party** to delegate its internal state to its own __State__ classes. Assuming we construct a proper state machine that represents the behavioral flow, we can assume it works properly, without external interference.
    - Fixed, strict formatting. This could cause issues down the line, but allows for one template to cover all cases.
      - It is convenient to have each GameState have an `onStart()`, `onEnd()`, and `update()`, thus, the simple flow is:
      ```
      onStart()
      begin loop:
        check exit condition:
            onEnd() OR handleTransition()
            exit
        update()
        repeat loop
      ```
      - States that have no need for `onEnd()` and `onStart()` simply do not define one. An empty implementation in the superclass is provided as an "on-demand" hook.
- Alternative approach:
  - Use `if` chains for logic, cleaning up messy `update()` blocks by dividing core logic into separate functions.
  - Extract state transitioning functionality into an individual function, to be called as boilerplate in the scheduler.
    - This would be convenient and save a lot of cumbersome class boilerplate (especially since it's Java), but enforcing this strictly has its own conveniences, including strict definitions for stopping and starting.