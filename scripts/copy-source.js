/**
 * @file 把编译前的源码复制进 dist，供页面侧栏「项目源码」展示。
 * 构建产物目录本身被 git 忽略，Release 时由 build 脚本重建。
 */
const fs = require('fs')
const path = require('path')

const source = path.join(__dirname, '..', 'src', 'main', 'cljs_learning', 'app.cljs')
const target = path.join(__dirname, '..', 'dist', 'source', 'cljs_learning', 'app.cljs.txt')

fs.mkdirSync(path.dirname(target), { recursive: true })
fs.copyFileSync(source, target)
console.log(`source copied -> ${path.relative(process.cwd(), target)}`)
