# Java Todo アプリ

小規模なコマンドライン TODO アプリケーションです。永続化にはプロジェクト直下の `data/todos.db` を使用し、以下の操作を提供します。

- 登録: `add <説明> [--due YYYY-MM-DD]`
- 一覧表示: `list`
- 完了: `complete <id>`
- 再オープン: `reopen <id>`
- 削除: `delete <id>`

## 前提条件

- Java 21 以上
- POSIX シェル (WSL / Linux / macOS) ※Windows の場合は WSL 推奨

## ビルドとテスト

```bash
./scripts/test.sh
```

上記コマンドは以下を実施します。

1. `out/main`, `out/test` ディレクトリをクリーンアップして再コンパイル
2. Java 組み込みの `assert` を用いた軽量テストスイート `TodoServiceTest` の実行

テスト失敗時は非ゼロコードで終了します。

## 実行方法

1. まずビルド (またはテスト) を行います。

   ```bash
   ./scripts/build.sh
   ```

2. CLI を起動します。

   ```bash
   java -cp out/main com.example.todo.TodoCli list
   java -cp out/main com.example.todo.TodoCli add "Finish docs" --due 2025-10-31
   ```

### データファイルの変更

デフォルトの保存先は `data/todos.db` です。別ファイルを利用したい場合は `--data-file` オプションを指定してください。

```bash
java -cp out/main com.example.todo.TodoCli --data-file /tmp/mytodos.db list
```

## エラーハンドリングと設計方針

- 入力検証: 空文字の説明や不正な日付は拒否します。
- 一貫性保持: 書き込み時は一時ファイルに保存してから置き換え、途中失敗による破損を防ぎます。
- テスト: サービス層の主要な正常系・異常系 (重複完了、存在しない ID 操作など) をカバーしています。
- 拡張性: 永続化部分は `TodoRepository` インターフェースを介しており、データソースの差し替えが容易です。

## 既知の制約

- 依存ライブラリを利用していないため、JSON ではなく独自フォーマットで保存しています。
- CLI はシンプルな手動パースのため、複雑なオプション体系には対応していません。

