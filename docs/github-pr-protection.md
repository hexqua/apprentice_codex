# GitHub PR 保護設定（`main`）

このリポジトリでは `main` への反映を PR に統一し、`PR CI / build` と `PR CI / gametest` が成功しない限りマージしない。Codex Cloud のスマートトリガーレビューは PR レビュー補助として使い、CI と人間の判断を置き換えない。

## 1. Actions セキュリティ設定

GitHub の `Settings` -> `Actions` -> `General` で次を設定する。

- `Actions permissions`: `Allow select actions and reusable workflows`
- GitHub 所有 action は許可する
- 明示許可する追加 action は `gradle/actions/wrapper-validation@50e97c2cd7a37755bbfafc9c5b7cafaece252f6e` のみとする
- `Workflow permissions`: `Read repository contents permission`
- `Allow GitHub Actions to create and approve pull requests`: `Off`
- `Require actions to be pinned to a full-length commit SHA`: `On`
- self-hosted runner は使わない

補足:

- この CI は secrets を使わない。
- workflow は `pull_request` のみで動かし、`pull_request_target` は使わない。
- `gradle/actions/wrapper-validation` を先に実行し、PR から差し替えられた wrapper をそのまま叩かない。
- `build` と `gametest` は `gradle/ci-gson-mirror.init.gradle` を指定する。Maven Central の HTTP 429 を回避するため、設定プラグインとプロジェクトの依存解決で `com.google.code.gson:gson` と `com.google.code.gson:gson-parent` を Google Cloud Storage の Maven Central ミラーから取得する。通常のローカル Gradle コマンドにはこの設定は適用されない。

## 2. bootstrap 手順

target branch に workflow が存在しない段階で required check を先に有効化すると、`Expected — Waiting for status to be reported` のまま詰まることがある。`main` では次の順序を必ず守る。

1. `main` 向け workflow を含む PR を作る
2. required status check はまだ有効化しない
3. その PR で `PR CI / build` と `PR CI / gametest` が 1 回成功することを確認する
4. PR を `Create a merge commit` で `main` に取り込む
5. `main` 上に `.github/workflows/pr-ci.yml` が存在することを確認する
6. その後で ruleset に check run `build` と `gametest` を required check として追加する

## 3. `main` の Ruleset

GitHub の `Settings` -> `Rules` -> `Rulesets` で `main-pr-ci-protection` を作成する。

- Target branches: `main`
- Restrict deletions: `On`
- Block force pushes: `On`
- Require a pull request before merging: `On`
- Allowed merge methods: `merge`, `rebase`
- Required status checks:
  - `build`（GitHub Actions）
  - `gametest`（GitHub Actions）
- Require branches to be up to date before merging: `On`

補足:

- `Squash and merge` は repository settings 側で無効化する。
- 通常変更は `Create a merge commit` を使う。
- バージョン更新 PR だけ `Rebase and merge` を使ってよい。
- GitHub の画面上では workflow 名込みで `PR CI / build` と `PR CI / gametest` と表示されることがあるが、ruleset には check run `build` と `gametest` を登録する。

必要に応じて次も有効化する。

- Dismiss stale pull request approvals when new commits are pushed
- Require conversation resolution before merging

## 4. Codex Cloud スマートトリガーレビュー

- PR 作成後、Codex Cloud のスマートトリガーレビューを走らせる。
- 指摘が出た場合は、修正するか、見送る理由を PR 上で明示する。
- Codex Cloud が付けた P0～P3 はそのまま採用せず、具体的な実害、影響範囲、再現性からローカルのレビュー基準で再評価する。
- PR 説明、リリースノート、移行ガイドなどの運用・文書上の不足だけを実装 Finding または release blocker としない。必要な場合は独立した Note として扱い、P3 相当を上限とする。
- AGENTS.md で許容するリソース構成・一般設定の意図した変更は、正式リリース後も簡潔な PR 内申し送りで扱う。ユーザー要求・変更説明から意図が分かれば定型宣言は不要とし、互換変換や詳細な移行案内の欠如だけでは実装 Finding または merge を妨げる理由としない。申し送り不足は必要な場合だけ P3 相当の Note とする。意図しない互換性破壊、必要な資産保護の欠落、起動不能や権限制約の突破は、案内の有無とは切り離して具体的な実害に基づき判定する。
- スマートトリガーレビューは必須 CI の代替にしない。`build`、`gametest`、人間のレビューを最終判断に使う。
- 将来、Codex Cloud 側で安定した check 名を required status check にできる状態になった場合のみ、Ruleset への追加を検討する。

## 5. Merge 運用

- `main` への直接 push は行わず、バージョン更新を含めて PR で流す。
- このリポジトリでは通常変更は `Create a merge commit` を使う。
- バージョン更新 PR だけは、`main` 上の見た目を直積みに近づけるため `Rebase merge` を使ってよい。
- `Squash merge` は無効化し、`Rebase merge` は有効のまま残す。

## 6. 受け入れ確認

1. 軽微な変更で `main` 向け PR を作成し、`PR CI / build` と `PR CI / gametest` が自動起動することを確認する。
2. workflow を含む最初の PR では、required check 未設定の状態で CI 成功後に merge できることを確認する。
3. workflow 反映後に ruleset へ check run `build` と `gametest` を required check として追加する。
4. 以後の PR では、両checkが成功しない限り merge できないことを確認する。
5. merge 可否まで確認したい場合は、無害な docs 変更を使った検証 PR を 1 本だけ merge してもよい。
6. Codex Cloud のスマートトリガーレビューが PR 上で確認でき、指摘の対応状況を追えることを確認する。
