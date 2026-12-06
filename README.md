# BreedMod（第一阶段）

Cobblemon 的指令式繁殖模组：`/breed` 打开箱子 GUI，选择两只宝可梦并校验是否能繁殖。

> 当前是**第一阶段**：工程骨架、指令、GUI、父母选择、繁殖校验。
> 产蛋、遗传、蛋物品、走路孵化在第二阶段。

---

## 不用装开发工具：用 GitHub 云端构建

### 1. 注册 GitHub

打开 https://github.com 注册（免费）。

### 2. 新建仓库

右上角 **+** → **New repository** → 名字随便填（如 `breedmod`）→ 选 **Public** → **Create repository**。

### 3. 上传工程

在仓库页面点 **Add file** → **Upload files**，把解压后的**所有文件和文件夹**拖进去（包括 `.github` 文件夹，它负责自动构建）。

如果浏览器看不到 `.github` 文件夹，就手动建：

- **Add file** → **Create new file**
- 文件名填 `.github/workflows/build.yml`
- 把工程里 `.github/workflows/build.yml` 的内容粘进去
- 点 **Commit changes**

最后确保仓库根目录能看到：

```
build.gradle
settings.gradle
src/
.github/
```

点 **Commit changes** 提交。

### 4. 等它自动编译

点仓库上方的 **Actions** 标签：

- 如果显示黄色圆点 → 正在编译，等 3–5 分钟；
- 绿色勾 → 成功；
- 红色叉 → 失败，点进去把红色日志复制发我。

### 5. 下载成品

点进那次运行 → 页面最下面 **Artifacts** → 下载 **breedmod-jar** → 解压得到 `breedmod-0.1.0.jar`。

### 6. 安装

把 jar 放进服务端 `mods/`，重启，输入 `/breed`。

需求：`fabric-api` + `cobblemon`。

---

## 本地构建（有开发环境时）

```bash
gradle build
```

产物在 `build/libs/`。

---

## 界面

27 格箱子：

```
槽位 10：父方 1（点击循环切换队伍）
槽位 14：父方 2
槽位 22：确认繁殖
其余：填充物
```

校验规则：同蛋组、异性、非未发现组、非双百变怪、无性别需配百变怪、不能同一只。

## 配置

`config/breedmod.json`：

```json
{
  "title": "繁殖",
  "gui": {
    "parent1_slot": 10,
    "parent2_slot": 14,
    "confirm_slot": 22,
    "filler": "minecraft:gray_stained_glass_pane"
  },
  "hatch": { "steps_per_cycle": 200 }
}
```

## 第二阶段计划

- 注册 `breedmod:pokemon_egg`（Cobblemon 没有自带蛋物品）；
- 3 项 IV 继承 + 力量道具、性格（不变之石）、特性、球种；
- 父母保留、消耗携带道具；
- 蛋按水平移动距离累计孵化；
- 冷却与权限。

## 排错

构建失败把 Actions 的红色日志发我；运行报错把 `logs/latest.log` 里 `breedmod` 相关几行发我。
