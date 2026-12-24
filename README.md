# FileBackuper

Java 製のシンプルなファイルバックアップツールです。

Full Backup（完全バックアップ）と Diff Backup（差分バックアップ）に対応しています。

## 機能

- **Full Backup**：指定したディレクトリのファイル・ディレクトリをすべてバックアップ
- **Diff Backup**：Full Backup と現在のディレクトリを比較し、追加・変更・削除を記録
- **Restore**：Full Backup からファイルを復元
- **Diff Restore**：Full Backup に Diff Backup を適用して復元
- **Verify**：バックアップと元データの整合性を SHA-256 で検証

## 必要環境

- Java 21 以上

## 使用方法

### Full Backup

```bash
backuper full <source> <destination>
```

指定したディレクトリを完全バックアップします。

### Diff Backup

```bash
backuper diff <source> <destination> <base>
```

Full Backup と現在のディレクトリを比較し、差分を作成します。

差分の記録には `diff.log` を使用します。

記録される操作：

| 操作 | 説明 |
|---|---|
| `[NEW]` | 新しいファイル |
| `[CHANGE]` | 変更されたファイル |
| `[DELETE]` | 削除されたファイル |

**注意：** 現在の Diff Backup は、指定した Full Backup を基準に比較します。前回の Diff Backup からの変更を追跡する仕組みはありません。

### Restore

```bash
backuper restore <backup> <destination>
```

Full Backup から指定したディレクトリへ復元します。

### Diff Restore

```bash
backuper drestore <backup> <destination> <diff...>
```

Full Backup を復元した後、指定した Diff Backup を順番に適用します。

複数の Diff Backup を指定する場合は、作成時の順序で指定してください。

### Verify

```bash
backuper verify <source> <backup>
```

元データとバックアップを SHA-256 で比較し、整合性を検証します。

検証結果：

| 表示 | 説明 |
|---|---|
| `Passed` | 一致したファイル |
| `Missing` | バックアップに存在しないファイル |
| `Mismatch` | 内容が一致しないファイル |
| `Extra` | バックアップにのみ存在するファイル |

### Help

```bash
backuper help
```

使用可能なコマンドを表示します。

## 注意事項

- Diff Backup は Full Backup を基準とした差分です。
- 複数の Diff Backup を連続して作成する場合、比較対象の状態に注意してください。
- Diff Restore は Diff Backup を指定した順番に適用します。
- 復元先に既存のファイルがある場合、同名ファイルは上書きされます。
- バックアップを実行する前に、保存先と元データのパスを確認してください。