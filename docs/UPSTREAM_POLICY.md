# Upstream-first development policy

PAQT is an independent fork of [Peek](https://github.com/plhery/peek-delivery-tracker), not a parallel implementation whose goal is to diverge unnecessarily. Contributors should preserve the ability to bring upstream improvements into PAQT and, wherever practical, contribute shared improvements back to Peek.

## 1. Classify every change before implementing it

For each proposed feature, bug fix, refactor, performance improvement, security fix, privacy improvement, or database change, decide whether it is:

- **Shared improvement**: useful to both Peek and PAQT without depending on PAQT branding, infrastructure, product decisions, or services.
- **PAQT-specific change**: required by PAQT's independent identity, package/application IDs, branding, distribution, service configuration, or an explicitly different product decision.
- **Upstream-incompatible change**: valuable to PAQT but not suitable for Peek, or not accepted upstream.

When in doubt, prefer the shared design and discuss the classification in the issue or pull request before building a fork-only implementation.

## 2. Shared improvements: upstream first

For a shared improvement:

1. Inspect the current upstream implementation and its contribution guidance.
2. Design the smallest maintainable change that benefits both projects.
3. Open an issue or discussion upstream first when the design is substantial or needs maintainer agreement.
4. Submit the implementation to [Peek upstream](https://github.com/plhery/peek-delivery-tracker) when appropriate.
5. Keep PAQT's implementation aligned with upstream. Prefer receiving the accepted change through the normal upstream synchronization process instead of independently reimplementing it.
6. If upstream declines, does not respond, or cannot accept the change, document the reason and retain it in PAQT only if it remains worthwhile and maintainable.

Do not create a PAQT-only variant of a generally useful fix merely for convenience. Avoid duplicate implementations and unnecessary divergence.

## 3. PAQT-specific changes

Implement directly in PAQT when the change genuinely belongs to the fork, for example:

- PAQT name, visual identity, application ID, package metadata and distribution.
- PAQT-specific release, signing, F-Droid and build configuration.
- PAQT-specific infrastructure, endpoints, service integrations or product decisions.
- Compatibility glue needed to keep PAQT independently identifiable while retaining upstream services.

Keep these changes isolated where practical so they do not obstruct future upstream merges. Do not silently change shared behavior or upstream service assumptions as part of a branding change.

## 4. Database, API and server compatibility

Database and API work deserves particular care because PAQT initially retains upstream services.

- Prefer changes that are useful to both projects and propose them upstream first.
- Database migrations must be append-only; do not rewrite migrations that have already shipped.
- Migrations must be backwards-compatible with the currently running server and app versions wherever possible.
- Add or update migration assertions and contract tests.
- Test migrations against a clean database and the supported upgrade path.
- Update API contracts first and regenerate derived types; do not hand-edit generated contract artifacts.
- Document operational requirements and deployment order. Apply a compatible database migration before deploying server code that depends on it; deploy server support before releasing clients that require it.
- Never deploy a PAQT-specific schema or server change to infrastructure PAQT does not control without explicit authorization and a reviewed rollout plan.

If a database or API change is PAQT-specific, explain why upstream cannot use it and how it affects compatibility and future synchronization.

## 5. Keep the fork easy to synchronize

- Keep commits focused and independently reviewable.
- Avoid editing upstream files for cosmetic reasons when a PAQT-specific resource, configuration, or adapter can achieve the same result.
- Do not rename or remove upstream concepts, identifiers, routes, database objects, or integrations unless the change is necessary and its compatibility impact is understood.
- Preserve upstream fixes when resolving merge conflicts. Resolve conflicts deliberately; never choose the PAQT side wholesale just to make a merge pass.
- Upstream synchronization creates a reviewable pull request. It must not merge automatically.
- After synchronization, run the relevant tests and inspect the diff for regressions in PAQT identity, services, build flavors, signing and distribution.

## 6. Pull request expectations

Every non-trivial pull request should state:

- Whether the change is shared, PAQT-specific, or upstream-incompatible.
- If shared, whether an upstream issue or pull request exists; include its link when available.
- If it is not being proposed upstream, explain why.
- Database/API/server compatibility, migration and deployment implications, where applicable.
- Tests run and any validation not yet completed.

Reviewers should challenge avoidable fork-only divergence and favor upstream-compatible solutions.

## 7. Licensing and third-party components

Follow PAQT's [LICENSE](../LICENSE), [NOTICE](../NOTICE), and the license of every third-party component. Do not assume that the main project's license applies to every dependency or service. In particular, review the Universal Parcel Scraper's separate licensing terms before changing, redistributing, or operating it commercially.

---

This policy is intended to keep PAQT independent in identity while collaborative in engineering: improve the shared project when possible, and maintain a fork-specific implementation only when there is a clear reason.
