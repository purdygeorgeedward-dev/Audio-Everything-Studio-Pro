# Studio development rules

- A question is not an instruction. Do not modify behavior without authorization.
- Follow the design references, not invented production graphics; keep renderer-supplied frames and labels consistent. Functional native controls are appropriate until approved artwork is integrated.
- Do not expose fake features or inert controls in builds. Gate every module by successful tests and real-device validation.
- One project, one sample-clocked audio engine. No network or disk operations in the audio callback.
- Preserve original media; edits and effects are non-destructive.
- Audit every dependency, sample, preset and model license before redistributing. Do not add donations or third-party marketing links.
- Include all approved fixes in the next build; record changes, verification and remaining device tests in docs/DEVLOG.md. Follow semantic versioning.
