# 如何将Spring Framework项目推送到个人GitHub仓库

本指南将介绍如何将Spring Framework项目推送到你个人的GitHub仓库。

## 前提条件

1. 你需要有一个GitHub账户
2. 你需要在GitHub上创建一个空的仓库
3. 你需要生成一个Personal Access Token用于身份验证

## 操作步骤

### 1. 在GitHub上创建新仓库

1. 登录你的GitHub账户
2. 点击右上角的"+"号，选择"New repository"
3. 给仓库起一个名字（比如`my-spring-framework`）
4. 选择设为公开或私有
5. **重要**：不要初始化仓库（不要勾选"Initialize this repository with a README"、".gitignore"或"license"）
6. 点击"Create repository"

### 2. 生成Personal Access Token

1. 访问 https://github.com/settings/tokens
2. 点击 "Generate new token"
3. 给token起个名字，比如"My Spring Framework Push"
4. 选择适当的权限（至少需要repo权限）
5. 点击 "Generate token"
6. 复制生成的token并保存在安全的地方

### 3. 更改本地仓库的远程URL

在项目根目录下执行以下命令，将远程URL更改为你的GitHub仓库地址：

```bash
# 查看当前远程仓库设置
git remote -v

# 更改远程仓库URL
git remote set-url origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git

# 验证更改
git remote -v
```

### 4. 推送代码到GitHub

执行以下命令将代码推送到你的GitHub仓库：

```bash
# 推送当前分支到远程仓库
git push -u origin BRANCH_NAME

# 如果提示输入用户名和密码
# 用户名：你的GitHub用户名
# 密码：你生成的Personal Access Token（不是GitHub密码）
```

## 故障排除

如果遇到身份验证问题，可以尝试以下解决方案：

1. 配置Git使用凭证助手：

```bash
git config --global credential.helper osxkeychain
```

2. 或者在远程URL中包含凭据（不推荐用于公共计算机）：

```bash
git remote set-url origin https://YOUR_USERNAME:YOUR_TOKEN@github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
```

## 注意事项

1. Personal Access Token应该像密码一样保护，不要分享给他人
2. 如果Token泄露，请立即在GitHub上撤销并生成新的Token
3. 推送大型项目可能需要一些时间，请保持网络连接稳定
