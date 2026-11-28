# Security policy

## Reporting a vulnerability

Please do not report security problems in public issues or pull requests.

Use GitHub's private reporting instead: open the **Security** tab of this repository and choose **Report a vulnerability**. Include what you found, how to reproduce it, and which version or commit is affected.

You can expect a first reply within 7 days. Bloom is maintained by one person, so fixes take as long as they take, but you will be told where things stand.

## Scope

Bloom is an early-stage engine and its API is not stable. Only the latest commit on `master` and the latest published release are supported.

Of particular interest are problems in anything that parses untrusted data: asset loaders (images, meshes), and in the future the network layer.

## Dependencies

Bloom relies on third-party libraries such as LWJGL and JOML. A flaw in one of them should be reported to that project. If Bloom ships an affected version, tell us as well.
