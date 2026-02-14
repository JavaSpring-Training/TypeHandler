# Great Candidates for Additional Resolution Strategies

* ExactTypeOnly
* MostSpecificExactThenAssignable
* PriorityFirst
* SpecificityFirstThenPriority
* PreferConcreteOverInterface
* SealedHierarchy (opt-in strictness)
* Composite (pipeline)
* BestScore
* AllMatch

---

## Exact Type Only

**ExactTypeOnlyResolutionStrategy**

**Policy:** only resolve a handler whose `supportedType()` is exactly `value.getClass()`.

- ✓ deterministic
- ✓ great for strict APIs (no polymorphic surprises)
- ✓ very fast
- x less flexible (interfaces/supertypes won't match)

**Use When:** you treat subtypes as semantically different and want explicit
handler registration per concrete type.

---

## Most Specific Then Assignable

**MostSepcificThenAssignableResolutionStrategy**

**Policy:** try exact match first; if non, fall back to `MostSpecific`.

- ✓ deterministic
- ✓ avoids "accidental" parent handler grabbing a subtype when an exact handler exists
- ✓ keeps polymorphic behavior as fallback

**Use When:** you want polymorphism, but exact handlers should always win.

---

## Priority First

**PriorityFirstResolutionStrategy**

**Policy:** choose highest "priority" handler among those that support the value; break ties
by specificity; then by order.

This requires an *optional* interface:

```java
public interface HasPriority {
    int priority(); // higher wins
}
```

Strategy can check `instanceof HasPriority`.

- ✓ deterministic
- ✓ works both inside and outside Spring
- ✓ makes "business precedence" explicit and testable
- x ads one more concept (priority)

**Use When:** "this handler should win even if not the most specific type match"

---

## Specificity First Then Priority

**SpecificityFirstThenPriorityResolutionStrategy**

**Policy:** choose most specific; if tie at same distance, choose the highest priority; then order.

This is great if you want to preserve "polymorphic safety" as the primary rule

---

## Prefer Concrete Over Interface

**PreferConcreteOverInterfaceResolutionStrategy**

**Policy:** when there's a tie in BFS distance, prefer handlers whose `supportedType()` is a
**concrete class** over those targeting an **interface** (or the reverse).

Why it's useful: in Java, interfaces can create "too many matches". This gives teams a
consistent rule instead of relying on list order.

- ✓ deterministic
- ✓ solves common "marker interface vs concrete base class" ambiguity
- ! can surprise people if undocumented (but easy to explain)

Variants:

- prefer interface handlers (for "capability-based" dispatch)
- prefer concrete handlers (for "inheritance-based" dispatch)

---

## Sealed Hierarchy

**SealedHierarchyResolutionStrategy**

**Policy:** if the runtime type is within a sealed hierarchy, resolve only within that
hierarchy's known permitted types/branches, otherwise return `null`.

This is niche but very clean in Java 17+ ecosystems that use sealed types to model domains.

- ✓ deterministic
- ✓ very teachable ("sealed types define the plugin surface")
- x narrower applicability

---

## Composite

**CompositeResolutionStrategy**

**Policy:** try multiple strategies in order until one resolves.

Example:

1. `ExactTypeOnly`
2. `MostSpecific`
3. `FirstMatch` (as last resort)

- ✓ deterministic
- ✓ extremely practical; avoids forcing people to pick one global behavior
- ✓ keeps each strategy small and focused
- x adds one small combinator type

This one is a *high* value strategy because it's resusable everywhere.

---

## Best Score

**BestScoreResolutionStrategy**

**Policy: ** each candidate gets a score; highest score wins; ties break by order.

Score inputs could include:

- type distance (negative points per hop)
- optional priority (`HasPriority`)
- optional "exact match bonus"
- optional "interface penalty/bonus"

This is basically a generalized version of #2-#5

- ✓ deterministic
- ✓ very extensible without adding new strategy classes
- x needs careful docs (people can over-tune it)

---

## All Matches

**AllMatchesResolutionStrategy**

This is an odd one out because the `ResolutionStrategy` returns one handler, but it's genuinely useful:

- "apply all maching handlers" (e.g., validation rules, enrichers, interceptors)
- ordering matters, but policy still controls ordering

Additional interface:

```java
public interface MultiResolutionStrategy {
    <TYPE, H extends SupportsType<? extends TYPE>> List<H> resolveAll(List<? extends H> candidates, TYPE value);
}
```
