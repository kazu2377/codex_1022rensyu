# タイトル
`--data-file` のみ指定した場合にコマンド値として誤解釈される

## 概要
CLI を `todo --data-file custom.db` のようにグローバルオプションのみで起動すると、オプション値をコマンドとして扱い、`Unknown command: custom.db` が出力される。

## 発生手順
1. プロジェクトをビルドする `./scripts/build.sh`
2. `java -cp out/main com.example.todo.TodoCli --data-file custom.db` を実行

## 期待される結果
Usage メッセージを表示し、グローバルオプションだけではコマンドが不足していることを知らせる。

## 実際の結果
`custom.db` をコマンドとして認識し、`Unknown command: custom.db` を stderr に出力する。

## 補足
- 発生箇所: `src/main/java/com/example/todo/TodoCli.java:158-193`
- 回避策: コマンドもしくは `help` を明示的に指定する。
- テスト: `TodoServiceTest#testCliHandlesOnlyGlobalOption` で再現。
