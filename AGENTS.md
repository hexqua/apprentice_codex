# AGENTS.md

このファイルは、このリポジトリで作業する人間/AIエージェント向けの共通ルールを定義する。

## 0. 言語ポリシー
- 本プロジェクトでのやり取り、ドキュメント、レビューコメントは原則として日本語を使用する。
- プレイヤー向けテキストは、`lang` による言語選択ができる場合は `lang` を使用し、言語選択ができない部分は英語を必須とする。
- `src` 内の `config` 配下にある `comment` 引数と、プレイヤー向けの GitHub Issue フォームは言語選択ができないため、英語を必須とする。
- ソースコードに埋め込む GameTest の Assert メッセージ、例外メッセージ、ログなどの開発者向け診断文字列は、既存実装および Minecraft / 外部 MOD の出力との一貫性と検索性を保つため、英語で記述する。テストの意図を説明するコメントは日本語で記述する。
- GitHub PR は開発者向けのため原則として日本語を使用する。ただし、他の開発者が英語で作成した PR は許容し、日本語への統一を要求しない。
- コミットメッセージは日本語で記述する。
- 外部資料が英語の場合は、日本語で要点を補足する。ツール仕様などで英語が必須の箇所のみ、必要最小限で英語を使用する。

## 1. 目的
- Apprentice's Codex を開発し、主に Iron's Spells 'n Spellbooks 向けの追加コンテンツを提供する。
- 作業手順、品質基準、言語ポリシー、レビュー観点をそろえ、再現性のある開発を行う。

## 2. 開発環境
- 開発対象: Minecraft 1.21.1
- Mod ローダー: NeoForge 21.1.249
- 言語/実行環境: Java 21
- ビルドツール: Gradle Wrapper（Windows では `./gradlew.bat` を使用）
- 主要依存 MOD: Iron's Spells 'n Spellbooks（1.21.1-3.16.3）, Iron's Lib（1.21.1-2.2.0）, Curios（9.5.1+1.21.1）, GeckoLib（4.9.3）
- ローカルでは `JDK21_HOME` を設定し、必要に応じて `.\scripts\use-java.ps1` で `JAVA_HOME` を切り替える。
- `1.20.1-main`（1.20.1）を触る場合のみ Java 17 を使う。

## 3. 実行コマンド
- Java 21 を一時適用:
```powershell
.\scripts\use-java.ps1
```
- Java 17 を一時適用（`1.20.1-main` / 1.20.1 作業用）:
```powershell
.\scripts\use-java.ps1 -Version 17
```
- 通常ビルド:
```powershell
.\scripts\use-java.ps1
./gradlew.bat build
```
- GameTest サーバー:
```powershell
.\scripts\use-java.ps1
./gradlew.bat runGameTestServer
```
- 機能・計算の自動テストは原則として GameTest にまとめ、各 `runGameTestServer...` を対応構成のテスト一式を確認する入口とする。純粋計算もワールド状態に依存しない独立した GameTest とし、JUnit等の別基盤は単体での高速な反復実行が必要になった時点で、全件実行の入口を維持する方法も含めて再検討する。
- optional MOD 連携 GameTest:
```powershell
.\scripts\use-java.ps1
./gradlew.bat runGameTestServerCompat
./gradlew.bat runGameTestServerIncompatibles
./gradlew.bat runGameTestServerCreateSableAeronautics
./gradlew.bat runGameTestServerEasyMagic
./gradlew.bat runGameTestServerBetterCombat
./gradlew.bat runGameTestServerMalumBetterCombat
./gradlew.bat runGameTestServerEpicFight
./gradlew.bat runGameTestServerMalumEpicFight
```
- 開発クライアント（人間による手動確認用）:
```powershell
.\scripts\use-java.ps1
./gradlew.bat runClient
```
- optional MOD 付き開発クライアント（人間による手動確認用）:
```powershell
.\scripts\use-java.ps1
./gradlew.bat runClientCompat
./gradlew.bat runClientCompatEmi
./gradlew.bat runClientIncompatibles
./gradlew.bat runClientCreateSableAeronautics
./gradlew.bat runClientEasyMagic
./gradlew.bat runClientBetterCombat
./gradlew.bat runClientEpicFight
./gradlew.bat runClientMalumEpicFight
./gradlew.bat runClientEpicFightController
./gradlew.bat runClientCompatEasyBetter
```
- 手動確認時の一時的な optional MOD 追加:
```powershell
./gradlew.bat runClient "-PdevRuntimeMods=create,malum"
```
- IntelliJ IDEA 実行構成の同期:
```powershell
.\scripts\use-java.ps1
./gradlew.bat neoForgeIdeSync
```
- Datagen 再生成:
```powershell
.\scripts\use-java.ps1
./gradlew.bat runData
```
- jar 出力確認:
```powershell
Get-ChildItem build\libs\*.jar
```
- `runClient` は GUI を起動するため、CI やヘッドレス環境では実行しない。
- `runGameTestServer` はサーバー側の登録、データ読込、レシピ、生成まわりの検証に使う。renderer / screen など client 専用の起動・挙動は、人間が対応する `runClient...` 構成で確認する。
- テストの追加・修正・整理では [テスト設計・整理方針](docs/testing-policy.md) に従う。巨大なテストクラスは機能単位のクラス・パッケージへ段階的に分割し、処理結果・状態遷移・依存との接続を優先する。同方針は初版であり、今後のテスト修正で不都合が分かった場合は理由を示して見直す。
- 不安定なGameTestの調査では、同方針の「安定性と後片付け」にある事例を参照し、templateの範囲、entityの登録・UUID検索・chunkのtick状態、実際の命中先、cache・共有状態を必要に応じて確認する。再実行での成功と原因の解消を区別し、距離・期限・拒否境界を維持して修正する。
- `runGameTestServer` は専用 world `run/codex_gametest_clean` を毎回初期化してから起動する。通常の手動確認用 `run/world` は削除しない。
- `runGameTestServer...` は初期化後に `src/gametest/resources` の検証用データパックを専用 world へ配置する。このデータは配布 jar や通常 client には含めない。
- `runGameTestServer...` はプロファイル間で world と実行ディレクトリを共有するため、初回から必ず直列実行する。別プロセス・別ターミナル・サブエージェントへの分担でも並列起動しない。
- 1 回の Gradle 呼び出しにつき GameTest task は 1 つとし、先行する Gradle / server プロセスの終了を確認してから次を起動する。実行中の yield は終了ではなく、同じ実行を wait で追跡する。
- `runGameTestServerCompat` は Farmer's Delight / Spectrum / Create / Lodestone / Malum / Atlas API / Iron's Gems 'n Jewelry / Iron's Arms 'n Artifice 連携の確認に使う。
- `compat` / `compat_easy_better` は Spectrum 1.12.9 と必須の Revelationary 1.5.2 / Modonomicon 1.117.4 も読み込む。専用のSpectrum実行構成は設けず、clientでの切り分けには `-PdevRuntimeMods=spectrum` を使う。通常runtimeと `runData` にはSpectrumを読み込まない。本・強化レシピは `datagen/recipe/SpectrumEnchantmentRecipeDataGenerator.java` から生成し、生成JSONを直接編集しない。限界突破はSpectrum側の所有者進捗判定を維持し、解放条件を変更しない。1.20.1では通常compatへ追加せず、補正とConnector専用構成の注意は `docs/spectrum-enchantment-backport.md` を参照。
- Spectrumの採掘・伐採・経験値連携は `runGameTestServerCompat` で検証する。`SpectrumResonanceUnlockGameTests` の3件は、進捗未取得時のスポナー回収を拒否する期待動作を `required = false` で検査する上流修正検知用テスト。1.12.9では失敗が見込まれるが、解放済みの回収などの必須テストと区別して結果を報告し、Gradle成功を進捗制限の正常動作の証拠にしない。Spectrum不在の構成では省略する。
- `compat` / `compat_easy_better` は Magitech 2.4.6 と必須の Modonomicon / TerraBlender も読み込む。`-PdevRuntimeMods=magitech` は Magitech と前提一式（Lodestoneを含む）をclientへ追加する。Magitech連携は1.21.1専用でbackport対象外。
- `runGameTestServerMagitechBetterCombat` は Magitech と Better Combat の併用、両手持ち杖のオフハンド増幅器補正を確認する。手動確認は `runClientBetterCombat -PdevRuntimeMods=magitech` を使用する。
- `runClientIncompatibles` / `runGameTestServerIncompatibles` は、通常構成に公式非対応MODを追加し、正しく動作**しない**ことと非対応警告を確認する専用構成。互換性の保証や修正を目的とせず、通常の `compat` とは区別する。現時点では Accessories 1.1.0-beta.54 / Accessories Compatibility Layer 0.1.13 と必須の owo-lib 0.12.15.6-beta.1 を追加する。NeoForgeは通常構成と同じ21.1.249とする。
- `incompatibles` に将来の非対応MODを追加するときは、runtime module・依存・必須MOD IDを同時に更新する。通常構成や `compat` には自動追加しない。`-PdevRuntimeMods=incompatibles` で通常clientへ一時追加することもできる。
- `runGameTestServerIncompatibles` では、非対応として省略する4件と、`required = false` の上流修正検知用テストを区別する。任意テストは `AccessoriesIncompatibilityGameTests` と別シナリオクラスに配置し、正しい挙動を期待して、現在の非互換が残る間は失敗してよい。任意失敗を非互換の観測として報告し、Gradle成功や必須テスト成功を連携正常の証拠にしない。任意テストはこの構成だけで検証し、通常構成では成功として省略する。
- `runGameTestServerCreateSableAeronautics` は Create / Sable / Create Simulated / Create Aeronautics / Create Offroad の導入とサーバー起動確認に使う。
- `runGameTestServerEasyMagic` は Puzzles Lib / Easy Magic 連携の確認に使う。
- `runGameTestServerBetterCombat` は Cloth Config / Better Combat 連携の確認に使う。
- `runGameTestServerMalumBetterCombat` は Lodestone / Malum / Cloth Config / Better Combat の組み合わせ連携確認に使う。
- `runGameTestServerEpicFight` は Epic Fight 連携の確認に使う。
- `runGameTestServerMalumEpicFight` / `runClientMalumEpicFight` は Lodestone / Malum / Epic Fight の大鎌インネイト・投擲・Ascension 連携確認に使う。
- Codex が `runGameTestServer` 系を実行する場合、実行ツールによるプロセス強制終了 timeout は、1.21.1 では初回から最低 120 秒、`1.20.1-main` では最低 300 秒に設定する。
- 出力待機の yield とプロセス強制終了 timeout を混同しない。実行中として返された場合は wait で完了まで追跡し、yield を失敗や再実行として扱わない。
- 実行ツール側の timeout で中断した場合は、初回失敗の記録を保持したまま、同じ source で強制終了 timeout を前回の 2 倍以上へ延長して追加実行する。GameTest 自身が報告した test timeout にはこの延長規則を適用しない。
- いずれかの GameTest task が一度でも失敗した場合は、後続実行が成功しても失敗を省略せず、`.codex/skills/report-gametest-failure` を使用して観測結果を最終報告に残す。
- `runClientEpicFightController` は Epic Fight / Controlify / YACL を入れ、実機コントローラー入力を確認する。
- `runClientCreateSableAeronautics` は通常の client 環境へ Create / Sable / Create Aeronautics bundled jar を追加する。bundled jar には Create Simulated / Create Aeronautics / Create Offroad が含まれる。
- `runClientCompatEasyBetter` は compat + Easy Magic + Better Combat を入れた実環境寄りの手動バランス確認用。Epic Fight は含めず、自動テスト対象にも含めない。
- `runClientCompatEmi` は通常のCompat client構成へEMI 1.1.24を追加し、Spectrumのエンチャンターなどのレシピ表示を人間が確認する構成。既存JEIは維持する。EMIはこのclientだけに追加し、通常Compat、GameTest、datagenには追加しない。`runGameTestServerCompatEmi` は設けない。
- `runClientCompatEmi` はIDEAでもGradleタスクとして実行する。optional MODの追加は起動タスク側で行うため、生成されたApplication構成`ClientCompatEmi`では同じMOD構成にならない。
- IntelliJ IDEA から client 構成を起動して `Unsupported major.minor version 65.0` が出る場合は、Project SDK / Gradle JVM / 古い実行構成が Java 17 を参照している。IDEA 側を JDK 21 にそろえ、`neoForgeIdeSync` を再実行し、必要なら古い Minecraft run configuration を削除して再生成する。
- Botania は 1.21.1 側で API 依存を置いていないため、optional MOD profile には含めない。
- Better Combat と Epic Fight は干渉が大きいため、通常確認では同時投入しない。
- optional MOD の runtime 切替は Gradle の実行構成または `-PdevRuntimeMods=...` で行う。`build.gradle` の `runtimeOnly` / `localRuntime` コメントアウト解除運用は使わない。
- Iron's Arms 'n Artifice（1.21.1-1.1.0）は `compat` / `compat_easy_better` に含め、`-PdevRuntimeMods=irons_artifice` で個別追加もできる。通常構成では導入不要とする。
- 通常確認で `clean` は付けない。必要時のみ `./gradlew.bat clean build` を使う。
- `runData` の出力先は `src/generated/resources` であり、`src/generated/resources/.cache` に記録された生成物だけが再生成・差分管理される前提で扱う。
- 1.21.1 の `runData` は素材定義を上流の型・Codecで生成するため Iron's Gems 'n Jewelry / Atlas API を読み込む。素材と所属タグは `datagen/gems/GemsMaterials.java` で編集し、生成JSONは直接編集しない。今後のIron's Gems向け生成処理も `datagen/gems` に配置する。
- Magitech の祭壇レシピは上流の型・Codecで生成し、`runData` に Magitech / Modonomicon / TerraBlender / Lodestone を追加する。定義は `datagen/recipe/MagitechInfusionRecipes.java` で編集し、生成JSONは直接編集しない。通常runtimeへの追加や1.20.1へのbackportは行わない。
- 素材の効果は型付きビルダーへ指定し、アクションと品質係数は上流の `IAction` / `QualityScalar` を使用する。Jewelry 2.0.2 の `empty` パラメーターは上流のMap CodecがVoid値を読み込めないため、省略へ正規化する。
- `src/generated/resources/.cache` は Git 管理外のため、branch 切替・`cherry-pick`・手動コピーで持ち込んだ古い JSON は `runData` だけでは削除されない場合がある。

### クライアント検証の分担
- Codex の通常の自動検証は `build` と影響範囲に対応する `runGameTestServer...` までとする。必要な `runData`、静的解析、IDE Inspection は実施する。
- Codex は通常の検証として `runClient...` を起動しない。IDE 実行構成や直接起動など同等の経路も対象とし、Computer Use その他の GUI 操作による Minecraft client の自動検証を追加しない。
- クライアント挙動は人間が確認する。自動検証の成功だけで client の表示・操作を確認済みとしない。
- 実アカウントでのスキン・外側レイヤーの表示確認は人間が行う。起動方法は [実アカウントでの client 起動](README.md#実アカウントでの-client-起動) を参照。
- ユーザーが client の起動・自動操作を明示的に依頼した場合は、その範囲で実施できる。起動の依頼だけでは自動操作まで許可されたと扱わない。それ以外で例外が必要な場合は、具体的な問題、通常の検証で解決できない理由、実行範囲を示し、了承を得てから実施する。
- UI を変更した、GameTest では描画を確認できない、GUI 操作ツールが利用できるという事情だけで、例外を提案しない。
- 今回の変更で client の表示・入力・描画・アニメーション・音声、optional MOD 連携、client 専用の起動など人間の確認が必要な場合、または作業中に必要と判断した client 確認シナリオが残った場合は、`.codex/skills/report-client-verification` を使用し、最終報告へ引き継ぐ。無関係な変更に定型の手動確認を要求しない。
- 必要な自動検証とローカルレビューを終え、確認シナリオを出力した時点で人間へ引き渡してよい。人間確認が未実施または結果未把握であることだけを理由に、自動操作や作業継続へ進まない。確認状態は明示するが、人間に所定の報告・証跡提出・ステータス更新を義務付けない。

## 4. コーディング規約
- クラス/インターフェースは `PascalCase`、メソッド/フィールド/ローカル変数は `camelCase`、定数は `UPPER_SNAKE_CASE` を使用する。
- Java コード中の型参照には import と単純クラス名を使用し、不要な完全修飾クラス名（FQCN）を使用しない。
- FQCN は、同名の型や識別子との名前衝突により、import では参照先を一意に指定できない箇所に限って使用する。import の追加を避けるため、差分を小さく見せるため、または参照先を明示するためだけに使用しない。
- この FQCN 規則は Java コード中の型参照を対象とする。package / import 宣言や、設定・リフレクション等で必要なクラス名文字列は対象外とする。
- Java ファイルの変更後は import を整理し、未使用の import を削除する。無関係なファイルの一括整形は行わない。
- 不要な FQCN は IDEA の `UnnecessaryFullyQualifiedName` Inspection で確認する。共有設定では `ERROR` として扱うが、Gradle の build による強制は現時点では行わない。ビルド検査の有無にかかわらず、この規約を守る。
- レジストリ名、リソース ID、JSON ファイル名は `snake_case` を使用し、`apprenticecodex` 名前空間を前提にする。
- 追加要素の登録処理は既存の `registry` パッケージ構成に合わせ、初期化時に一元登録する。
- データ駆動で表現できる内容は `src/generated/resources` と datagen を優先し、ハードコードを最小化する。
- コメントは「何をしているか」より「なぜそうするか」を優先する。外部 MOD 仕様依存、ワークアラウンド、クライアント/サーバー差分、実行順依存、魔法値には日本語コメントを残す。
- テキストファイルは UTF-8（BOM なし）を原則とする。
- 日本語を含むファイルや文字化けが疑われるファイルを扱う場合は、英語で書かれた `.codex/skills/text-encoding-hygiene` を先に確認する。
- 依存関係の追加・更新では、ビルドで使用するバージョンを `gradle.properties` に集約し、必須依存を追加する場合は `neoforge.mods.toml` も更新する。外部アセット/ライブラリ利用時は `THIRD_PARTY_NOTICES.md` の追記要否を確認する。
- 明確に非互換と判明しているバージョン境界を拒否する上限は、理由と撤廃・更新条件をコメントしたうえで、例外的に `neoforge.mods.toml` へ直接記述してよい。

## 5. 変更フロー
1. 変更内容を 1〜2 文で決める（何を、なぜ変えるか）。
2. 実装前に、変更を「共通ロジック」「1.21.1 / NeoForge 固有の接着コード」「generated/resource 更新」「backport 対象外」に分けて考える。`main` の共通機能・共通不具合修正、registry、datagen/resource、依存変更、refactor を計画・実装・レビューする場合は `.codex/skills/backport-ready-development` を使う。
3. 実装する。
4. `git diff` / `git diff --name-status` で、依頼範囲外の整形、rename、コメント削除、文字化け差分が混ざっていないことを確認する。
5. コード、リソース、依存、datagen に影響する変更では `./gradlew.bat build` を成功させる。このビルドには明らかな文字化けと UTF-8 BOM の検査も含める。ドキュメントのみの変更では省略してよいが、最終報告に理由を残す。
6. サーバー側の登録、データ読込、レシピ、生成、GameTest 対象構造に影響する変更では `./gradlew.bat runGameTestServer` を成功させる。
7. `main` から `1.20.1-main` への backport では、1.20.1 側で `./gradlew.bat runGameTestServer` と `./gradlew.bat build` を成功させる。
8. optional MOD 連携に影響する変更では、対象に応じて特殊 GameTest を追加実行する。client 構成は上記の分担に従い、人間の手動確認に使用する。
   - Create / Lodestone / Malum / Farmer's Delight / Atlas API / Iron's Gems 'n Jewelry / Iron's Arms 'n Artifice: `./gradlew.bat runGameTestServerCompat`
   - Spectrum / エンチャント本作成・強化: `./gradlew.bat runGameTestServerCompat`
   - Create Aeronautics / Sable / Create Simulated / Create Offroad: `./gradlew.bat runGameTestServerCreateSableAeronautics`
   - Easy Magic / エンチャントメニュー: `./gradlew.bat runGameTestServerEasyMagic`
   - Better Combat / offhand / weapon_attributes: `./gradlew.bat runGameTestServerBetterCombat`
   - Malum + Better Combat / 大鎌コンボ切替: `./gradlew.bat runGameTestServerMalumBetterCombat`
   - Epic Fight / mixin / capabilities / item_skins: `./gradlew.bat runGameTestServerEpicFight`
   - Malum + Epic Fight / 大鎌インネイト・Ascension: `./gradlew.bat runGameTestServerMalumEpicFight`
   - client 側の連携確認（人間による手動確認）: 対応する `runClient...` 構成
   - 組み合わせバランス確認（人間による手動確認）: `./gradlew.bat runClientCompatEasyBetter`
9. client 専用 UI、renderer、screen、入力操作などに影響する変更では、`.codex/skills/report-client-verification` を使い、人間向けの確認シナリオを最終報告に含める。
10. コミット前に `.codex/skills/review-local-change` を使い、未コミット差分を変更せずにレビューする。
11. コミットはレビューしやすく、backport 対象を選びやすい粒度に分ける。共通ロジックと NeoForge 固有接着コードを可能な範囲で別コミットにし、無関係な整形や広域整理を混ぜない。
12. 機能としてコミット列が完成したら `.codex/skills/review-feature-branch` を使い、対象 base branch との差分全体をレビューしてから PR を作成する。
13. `main` へ取り込む変更は必ずブランチ + PR で流し、直 push しない。
14. PR では必須の GitHub Actions `PR CI / build` と `PR CI / gametest`、Codex Cloud のスマートトリガーレビュー、人間のレビューを確認する。スマートトリガーレビューは補助であり、CI と人間の判断を置き換えない。
15. 外部レビュー結果がそろった後に `.codex/skills/review-feature-branch` を再実行し、readiness が `Ready` であることを確認する。
16. 通常は merge commit で取り込む。バージョン更新だけは rebase merge を使ってよい。squash merge は使わない。

## 6. Code Review Rules

### Skill の使い分け
- コミット前の staged / unstaged / untracked 差分または指定コミットは `.codex/skills/review-local-change` でレビューする。
- base branch に対する機能ブランチ全体、PR、CI、Codex Cloud、人間レビューを含む readiness は `.codex/skills/review-feature-branch` で確認する。
- どちらの Skill もデフォルトではレビュー結果の報告だけを行い、明示指示なしに修正、stage、commit、push、PR コメント、merge を行わない。
- コードレビューでは、実行時・ビルド時・データ上の不具合を実装 Finding として優先する。PR 説明、リリースノート、移行ガイド、コミット構成、検証未実行などの運用・文書上の不足だけを実装 Finding にせず、重大な実装不具合を省略する理由にしない。
- ローカル変更レビューでは運用・文書上の不足をデフォルトで報告対象外とする。機能ブランチレビューで必要な場合だけ独立した Note とし、P3 相当を上限として readiness を下げない。

### 常設レビュー規則
- 追加・変更した要素は既存の registry 構成と EventBus 初期化へ登録し、未登録のままにしない。
- client 専用参照は client 初期化または適切な実行環境境界へ隔離し、専用サーバーから読み込まれる共通コードへ追加しない。
- client 由来の入力は不正値を想定するが、client の視線・選択結果を server 側で完全再現することは一律に要求しない。射程、権限・所有権、対象の有効性、置換・破壊可否、コスト、影響範囲など、server が守るべき制約の突破と具体的な実害で判断する。
- UX のため意図的に client / server 間の差を許容する変更では、許容する挙動と拒否すべき境界の両方を GameTest で明示する。重要な server 側制約が守られた既存仕様として確認できる場合は厳格化を修正方針にせず、テスト不足は検証状況または残余リスクとして示す。判断できない挙動をテスト追加だけで仕様化しない。
- ワールド・アイテム・プレイヤーの保存データと、それらが参照する content ID は、既存資産を失わないよう後方互換または migration を実装する。ベータ期間・正式リリース後とも共通とし、リワークでも収納物・装着物などの資産を保護する。
- lang キー、モデル・テクスチャ等のパス、レシピ・タグ、データパック定義などのリソース構成は、バランス調整・リワーク・実装整理に伴う意図した破壊的変更を正式リリース後も許容する。旧キー・旧パス・旧形式の維持や互換変換は一律に要求しない。
  - 外部のリソースパック・データパックの修正が必要になる変更は、PR 内で変更内容と主要な影響を簡潔に申し送る。ユーザー要求・変更説明から意図が分かる場合、別途「破壊的変更」という定型宣言は不要とする。通常のバランス変更まで破壊的変更として申し送ることは要求しない。
  - 個別キーの対応表、移行先の網羅、「移行先なし」の個別記載、専用の移行ガイドは必須としない。
  - リリースノートには、プレイ上の主要な変更や利用者に必要な作業がある場合に要点をまとめる。PR の申し送りを項目ごとに転記することは要求しない。
  - リソース配下の変更でも、保存済み資産の消失・破損や既存ワールドの読込不能につながる場合は、保存データの保護規則を適用する。ファイルの所在だけで互換性保護の要否を判断しない。
- 一般的なバランス・表示設定は、意図した改名・削除・既定値変更を許容し、互換変換を一律に要求しない。再設定が必要な場合は PR 内で主要な影響を簡潔に申し送る。権限・破壊許可・機能禁止などの管理設定は、旧設定が無視されて禁止操作が意図せず有効にならないよう保護する。
- 上記で許容する意図した変更について、互換変換や詳細な移行案内がないことだけでは実装 Finding、release blocker、readiness を下げる理由としない。申し送りの不足は運用・文書上の不足として扱う。意図しない互換性破壊、必要な資産保護の欠落、起動不能や権限制約の突破は、案内の有無とは切り離して具体的な実害に基づき判定する。
- generated/resource の削除・改名・出力パス変更では、旧出力の削除差分と target 側の再生成方針を追跡可能にし、stale 出力を残さない。
- 依存 MOD のバージョン条件は `gradle.properties`、`build.gradle`、`neoforge.mods.toml` で整合させる。TOML に固定上限がある場合、下限をその上限以上へ更新する変更では、同じ変更内で上限を撤廃または更新し、`build` と `runGameTestServer` を成功させる。
- Backport 候補では `.codex/skills/backport-ready-development` に従い、移植対象、1.20.1 側の補正、対象外要素を説明できるコミット列にする。

## 7. ドキュメント更新
- コード変更時に関連しやすいファイル: `gradle.properties`（バージョン）、`build.gradle`（依存/タスク）、`src/main/resources/META-INF/neoforge.mods.toml`（依存条件）、`README.md`（仕様/導入手順）、`THIRD_PARTY_NOTICES.md`（ライセンス）、`.codex/skills/**`（エージェント向け手順）。
- 関連ドキュメントは原則として実装変更と同じ PR、または追跡可能なリリース準備で更新し、差分の理由を追跡できる状態にする。案内の更新漏れだけではコードレビューの実装 Finding または release blocker としない。
- 実行手順や開発フローに影響する変更は `AGENTS.md` も同時更新する。
- GitHub Actions / Ruleset / merge / Codex Cloud レビュー運用に変更がある場合は `docs/github-pr-protection.md` も更新する。
- データパック系の利用者向け情報は順次 GitHub wiki へ移行する。README には詳細仕様を戻さない。

## 8. ブランチ間取り込み（1.21.1 -> 1.20.1）
- `main`（1.21.1 / NeoForge）を開発基準ブランチとし、新機能と共通不具合修正は原則として `main` へ先に実装する。
- `1.20.1-main`（1.20.1 / Forge）は保守・backport先として扱い、利用価値、実装差、検証コストを確認して取り込み対象を選ぶ。
- 両ブランチが Iron's Spells 'n Spellbooks 3.x を使用している間は、Minecraft / loader / 外部 MOD 固有差分を除き、可能な範囲で機能をそろえる。
- Iron's Spells 'n Spellbooks 4.x の安定版へ移行する前に、3.x 系最終対応時点で両ブランチの共通機能をそろえる。
- 4.x の Casting API 移行中は、`main` の新機能追加を原則停止し、移行作業と致命的不具合修正を優先する。
- `main` の `neoforge.mods.toml` に直接記述する Iron's 4.0 未満の上限は移行完了までの一時的な互換性境界とし、4.x 対応時に同じ変更内で撤廃する。`1.20.1-main` では 3.x 系 LTS の互換性境界として対応する上限を維持する。
- 4.x 移行後の `1.20.1-main` は 3.x 系 LTS とし、完全な機能同一性は保証しない。既存ノウハウで低コストに実装できる要素は個別に採用を判断する。
- 将来 Minecraft 26.1.x 系へ対応する場合は、NeoForge の `main` を移植元とし、1.20.1 / Forge を経由するバケツリレーは行わない。
- `main` で backport 候補を計画・実装・レビューする場合は `.codex/skills/backport-ready-development` を使用する。
- `main` の非 `merge` コミットを `1.20.1-main` へ実際に取り込む場合は `.codex/skills/backport-1-20-1` を使用する。
- `main` と `1.20.1-main` の直接 `merge` は原則禁止とし、取り込み対象は個別コミット単位で扱う。
- `1.20.1-main` だけで必要になった修正は、`main` にも必要かを別途判断し、自動的な逆取り込みは行わない。

## 8.1 `main` の PR CI 運用
- `main` への反映は PR 経由のみとし、直接 push しない。
- required check は `PR CI / build` と `PR CI / gametest` とする。
- workflow は `pull_request` でのみ動かし、`pull_request_target` は使わない。
- CI では repository secrets を使わず、`GITHUB_TOKEN` は read-only に固定する。
- PR CI の `build` と `gametest` は、Maven Central の HTTP 429 対策として `gradle/ci-gson-mirror.init.gradle` を指定する。ミラーの対象は `gson` と `gson-parent` に限る。
- 通常変更は `merge commit` を使い、バージョン更新 PR だけ `rebase merge` を許可する。
- `squash merge` は使わない。
- bootstrap 詰まりを避けるため、workflow を target branch に載せる前に required check を有効化しない。手順は `docs/github-pr-protection.md` に従う。

## 9. Codex運用上の注意
- 日本語・中国語、翻訳、Markdown、resource、AGENTS.md、Skill を扱う場合や文字化けが疑われる場合は、英語で書かれた `.codex/skills/text-encoding-hygiene` を先に確認し、UTF-8（BOM なし）として扱う。
- 文字化け表示が見えた場合は編集を中断し、Skill の手順で正常表示を確認してから作業する。
- 編集は必要最小限の差分に限定し、変更後は `git diff` で依頼範囲外の削除や文字化けがないことを確認する。
- ユーザーが事前確認やローカルレビューを明示した作業では、明示指示があるまで push、PR 作成、リモート操作を行わない。

## 10. 直近の注意傾向
- 直近では Epic Fight 連携、簡体字中国語翻訳、説明文・字幕・GameTest 拡充が続いている。関連差分では、任意依存あり/なしの起動、翻訳キーの整合、サーバー側 GameTest の追加要否を優先して確認する。

## 11. 禁止事項
- 事前合意なしで大規模リファクタをしない。
- 機密情報をコミットしない。
