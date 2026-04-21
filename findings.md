# Findings & Scratchpad

## Property Implementation Specifications

### 1. Monotonicity (Function)
- **Class**: `MonotonicScaler`
- **Correct**: `f(x) = x * 1.5`.
- **Buggy**: `f(x) = (x == 50) ? 74 : x * 1.5`. If x=49, f(49)=73.5. If x=50, f(50)=74. If x=51, f(51)=76.5. Wait, 50 is fine. 
- **Better Buggy**: `f(x) = (x == 50) ? 72 : x * 1.5`. f(49)=73.5, f(50)=72 (Drop!).

### 2. Determinism (Function)
- **Class**: `DeterministicHasher`
- **Correct**: `f(input) = computeStableHash(input)`.
- **Buggy**: `f(input)` uses a `static HashMap` cache that isn't synchronized. In a multi-threaded `RandomTestGenerator2`, it might return `null` or a partial value during a race condition.

### 3. Injectivity (Function)
- **Class**: `InjectiveEncoder`
- **Correct**: Base64 encoding of a unique ID.
- **Buggy**: `f(x) = x.id ^ (x.id >>> 32)`. (32-bit fold of a 64-bit ID - collisions guaranteed but rare for small IDs).

### 4. Symmetric Relation (Relation)
- **Class**: `SymmetricDistance`
- **Correct**: `R(a, b) := distance(a, b) < threshold`.
- **Buggy**: `R(a, b) := distance(a, b) < threshold` but `distance` is calculated using `float` and the threshold check has a tiny epsilon that is applied only on one side.

### 5. Anti-Symmetric Relation (Relation)
- **Class**: `AntiSymmetricOrder`
- **Correct**: `a.id <= b.id`.
- **Buggy**: `a.id <= b.id` but if `a.name.equals("ADMIN")`, then `R(a, b)` is always true.

### 6. Asymmetric Relation (Relation)
- **Class**: `AsymmetricPrecedence`
- **Correct**: `a.timestamp < b.timestamp`.
- **Buggy**: `a.timestamp <= b.timestamp`. (Fails for `a.timestamp == b.timestamp`).

### 7. Transitive Relation (Relation)
- **Class**: `TransitiveDependency`
- **Correct**: Standard reachability in a DAG.
- **Buggy**: Reachability that fails if the path depth > 5.

### 8. Total Relation (Relation)
- **Class**: `TotalComparison`
- **Correct**: `a.val <= b.val || b.val <= a.val`.
- **Buggy**: Returns `false` if `a.val` or `b.val` is `NaN` or a special "undefined" constant.

### 9. Associativity (Function/Operator)
- **Class**: `AssociativeMerger`
- **Correct**: `List.addAll()`.
- **Buggy**: `(A + B) + C != A + (B + C)` because the merge logic adds a separator character only if the left operand is non-empty.

### 10. Homomorphism (Function)
- **Class**: `StructureMap`
- **Correct**: `f(x + y) = f(x) + f(y)` for modular arithmetic.
- **Buggy**: `f(x) = x % 100`, but for `x > 1000`, it uses `x % 99`.

### 11. Idempotence (Function)
- **Class**: `IdempotentCleaner`
- **Correct**: `s.replaceAll(" +", " ")`.
- **Buggy**: `s.replaceFirst(" ", "")`. (Multiple spaces require multiple calls).