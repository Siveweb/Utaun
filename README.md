# Utaun

Utaunは、人の声を録音せず、正弦波を組み合わせる方式（CSM合成）だけで
UTAU用の単独音（CV）音源を生成するアプリです。
機械っぽい・ロボットっぽい歌声を、ゼロから作れます。

足立レイの「正弦波で母音を作る」という考え方に影響を受けています。

**公式サイト:** https://siveweb.github.io/Utaun-site/

<a href="https://siveweb.github.io/Utaun-site/index.html">
  <img src="image/無題284_20261001224229.png" alt="Utaun公式サイト" width="150px"></a>

## ダウンロード

最新版は **ver-1.2.1 BETA**（プレリリース）です。
[Releases](https://github.com/Siveweb/Utaun/releases) から、
使っているOSのZIPを1つダウンロードして解凍してください。

- **Windows:** `utaun-windows.zip` の中の `utaun.exe` を起動
- **Mac:** `utaun-mac.zip` の中の `dist` フォルダにある `utaun.app` を起動
- **Linux:** `utaun-linux.zip` の中の `dist` フォルダにある実行ファイルを起動

必要なファイルは初回起動時に自動で配置され、oto.iniも自動生成されます。
手でファイルを置く作業はありません。

Linuxで試聴再生を使うには、`paplay`・`aplay`・`ffplay`・`mpv`・`play`
のどれか1つが入っている必要があります。

## できること

- 録音なしで、正弦波の組み合わせからUTAU単独音音源を生成
- 生成した音源のZIPを自動で作成
- UTAU / OpenUTAU の音源フォルダへ直接書き出し
- frqファイルの生成（ver-1.2.0〜）
- oto.iniの自動生成（ver-1.2.1〜）
- 声質プリセット：f3のオン/オフと0〜3のスライダーで、
  おっさん声〜アニメ声まで調整（ver-1.2.0〜）
- Windows / Mac / Linux 対応

## 関連

- Utaun-Mode（Dazumiii）: https://github.com/Dazumiii/Utaun-Mode

## コードの書き換え・プラグイン作成のルール

- コードを書き換えて試すときは、`.py` ファイルをダウンロードして、
  自分のパソコンの中（ローカル環境）で実験してください。
- 書き換えたコアやプラグインを、公式の許可なく一般公開しないでください。
- 「こう書き換えたよ！」「プラグイン作ったよ！」という報告は、
  実行画面のスクリーンショットや動画を添えて
  [GitHub Issues](https://github.com/Siveweb/Utaun/issues) へどうぞ。
- 書き換えたソースコードを `.exe` / `.app` / Linux実行ファイルなどの
  アプリ形式にビルドして公式に公開したい場合は、事前に相談してください。

利用条件の全文は [LICENSE.md](LICENSE.md) と公式サイトを見てください。

## 注意

公式以外で配布されているUtaunについては、作者・関係者は責任を持ちません。
安全のため、必ず公式GitHub（このリポジトリ）か、
公式サイトのリンクからダウンロードしてください。

---

## What is Utaun? (English)

Utaun generates UTAU CV voicebanks solely through composite sine wave
modeling (CSM synthesis) — no human voice recording needed.
Create machinery or robotic singing voices completely from scratch.

- Automatic ZIP generation, and direct export to UTAU / OpenUTAU folders
- frq file generation and voice presets (ver-1.2.0 and later)
- Windows / Mac / Linux

Download the ZIP for your OS from
[Releases](https://github.com/Siveweb/Utaun/releases),
or visit the [official website](https://siveweb.github.io/Utaun-site/).
See [LICENSE.md](LICENSE.md) for the terms of use.
