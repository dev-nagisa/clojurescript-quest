(ns cljs-learning.app
  (:require [clojure.string :as str]))

(def lessons
  [{:id "values" :level "基础" :tag "01 · 值与表达式" :title "先学会读前缀表达式" :summary "数字、字符串、布尔值和 nil 都是值；括号则表示一次调用。" :kind :concept :code "(+ 10 (* 2 3))\n;; => 16" :exercise "用一段表达式完成「10 + (2 × 3)」的计算。先自己想清楚括号怎么读，再点开看参考代码。" :answer-code "(+ 10 (* 2 3))\n;; 先算内层 (* 2 3) => 6\n;; 再算外层 (+ 10 6) => 16" :notes ["关键词：值、表达式、REPL" "先把每个括号当成一个可以求值的表达式。"]}
   {:id "let" :level "基础" :tag "02 · 绑定与作用域" :title "let 让中间结果有名字" :summary "绑定只在自己的词法作用域里生效，表达式最后一行就是返回值。" :kind :concept :code "(let [price 29\n      quantity 3]\n  (* price quantity))" :exercise "用 let 给单价和数量起名字，最后返回总价。想好再点开看。" :answer-code "(let [price 29\n      quantity 3]\n  (* price quantity))\n;; => 87" :notes ["关键词：let、作用域、返回值" "不要急着写 def，先用 let 描述局部推导。"]}
   {:id "fn" :level "基础" :tag "03 · 函数" :title "把行为当成数据传递" :summary "defn、fn 和匿名函数让复杂逻辑可以拆成小而可复用的片段。" :kind :concept :code "(defn greet [name]\n  (str \"你好，\" name))\n(greet \"ClojureScript\")" :exercise "定义一个带名字的打招呼函数，并用一个名字调用它。" :answer-code "(defn greet [name]\n  (str \"你好，\" name))\n\n(greet \"ClojureScript\")\n;; => \"你好，ClojureScript\"" :notes ["关键词：defn、fn、#()" "函数可以作为 map、filter、reduce 的参数。"]}
   {:id "branch" :level "基础" :tag "04 · 条件与逻辑" :title "if / when / cond 会帮你分岔" :summary "ClojureScript 只有 nil 和 false 是假值，其余值都是真值。" :kind :branch :code "(let [score 82]\n  (if (>= score 60)\n    \"通过\"\n    \"继续加油\"))" :exercise "输入一个分数，页面会按 if 的逻辑判断是否通过。试试 59 和 60 的差别。" :notes ["关键词：if、when、cond、truthy" "分支表达式也会返回值，所以能直接嵌进数据管道。"]}
   {:id "collections" :level "核心" :tag "05 · 集合与不可变数据" :title "vector、list、set、map" :summary "集合是 ClojureScript 的日常语言；assoc、update、conj 会返回新数据。" :kind :concept :code "(def user {:name \"Mia\"})\n(assoc user :level :advanced)" :exercise "给一个 map 添加新键并返回新 map，同时说明原数据为什么不会变。" :answer-code "(def user {:name \"Mia\"})\n(assoc user :level :advanced)\n;; => {:name \"Mia\", :level :advanced}\n;; user 本身仍是 {:name \"Mia\"}" :notes ["关键词：get、assoc、update、conj" "不可变不等于不能更新，而是每次更新都得到一个新值。"]}
   {:id "destructure" :level "核心" :tag "06 · 解构" :title "从数据形状里取出名字" :summary "解构可以把 map、vector 和嵌套数据直接拆成局部绑定。" :kind :destructure :code "(let [{:keys [name role]}\n      {:name \"Mia\" :role \"探索者\"}]\n  (str name \" 是 \" role))" :exercise "输入名字和身份，页面会用解构把两个字段拆出来再拼接成句子。" :notes ["关键词：:keys、:or、向量解构" "解构让函数参数和数据结构保持一致。"]}
   {:id "seq" :level "核心" :tag "07 · 序列抽象" :title "map / filter / reduce" :summary "先把集合变成序列，再用组合子描述一条清晰的数据流。" :kind :seq :code "(->> [1 2 3 4 5]\n     (filter odd?)\n     (map #(* % %))\n     (reduce +))" :exercise "输入逗号分隔的词，页面会用序列函数把它清洗成向量并转成大写。" :notes ["关键词：map、filter、reduce、惰性序列" "序列函数可以组合，复杂处理因此变得可读。"]}
   {:id "threading" :level "核心" :tag "08 · 线程宏" :title "把嵌套改写成数据管道" :summary "-> 和 ->> 会把当前值插入下一步调用，适合表达连续变换。" :kind :concept :code "(-> {:name \"Mia\"}\n    (assoc :role :learner)\n    (update :name str/upper-case))" :exercise "用 -> 把 assoc 和 update 连成一条管道：加上身份，再把名字转成大写。" :answer-code "(-> {:name \"Mia\"}\n    (assoc :role :learner)\n    (update :name str/upper-case))\n;; => {:name \"MIA\", :role :learner}" :notes ["关键词：->、->>、some->" "先写出每一步，再用线程宏让数据流顺着代码向下读。"]}
   {:id "atom" :level "状态" :tag "09 · 响应式状态" :title "atom 让界面有记忆" :summary "atom 用 swap! / reset! 管理独立状态，并能用 watch 观察变化。" :kind :atom :code "(def counter (atom 0))\n(swap! counter inc)\n@counter" :exercise "点击按钮观察 atom 的 swap! 如何改变计数，重置按钮则回到 0。" :notes ["关键词：atom、deref、swap!、watch" "这正是本页面保存进度和重新渲染的核心思路。"]}
   {:id "async" :level "状态" :tag "10 · 异步与事件流" :title "用 channel 思考异步" :summary "core.async 用 channel、go、>!、<! 描述事件流；这里用时间线模拟它。" :kind :concept :code "(go\n  (let [value (<! input-ch)]\n    (>! output-ch (str/upper-case value))))" :exercise "写出一个 go 块：从 input-ch 读值，转成大写后写进 output-ch。" :answer-code "(go\n  (let [value (<! input-ch)]\n    (>! output-ch (str/upper-case value))))\n;; 输入事件 → 转换 → 输出事件" :notes ["关键词：channel、go、<!、>!" "把异步流程想成一条可观察的消息管道。"]}
   {:id "interop" :level "浏览器" :tag "11 · JavaScript 互操作" :title "从 cljs 触碰浏览器" :summary "js/、.-、aget 和 DOM 事件让 ClojureScript 真正进入网页。" :kind :concept :code "(let [button (.getElementById js/document \"run\")]\n  (.addEventListener button \"click\" handler))" :exercise "用 js/document 找到按钮，并给它挂一个 click 事件监听器。" :answer-code "(let [button (.getElementById js/document \"run\")]\n  (.addEventListener button \"click\" handler))\n;; handler 会在点击时被调用" :notes ["关键词：js/、.-、DOM、事件" "本项目没有框架运行时，事件委托就是一个真实案例。"]}
   {:id "ui" :level "浏览器" :tag "12 · 声明式 UI" :title "用数据描述界面" :summary "把渲染拆成纯函数，让状态变化自然地映射为 HTML。" :kind :concept :code "(defn lesson-card [lesson]\n  [:button.lesson-card\n   (:title lesson)])" :exercise "用纯函数描述一个按钮组件的输出，说明数据如何变成界面。" :answer-code "(defn lesson-card [lesson]\n  [:button.lesson-card\n   (:title lesson)])\n;; 输入一份数据，输出一段界面" :notes ["关键词：纯函数、组件、渲染" "即使不用 hiccup，也可以保持声明式的 UI 思维。"]}
   {:id "spec" :level "工程" :tag "13 · 规格与测试" :title "让数据边界可验证" :summary "spec 和 cljs.test 帮你把“应该是什么”写成可以自动检查的约束。" :kind :concept :code "(s/def ::score (s/and int? #(<= 0 % 100)))\n(s/valid? ::score 82)" :exercise "为 0 到 100 的整数分数写一条 spec，并校验 82 是否合法。" :answer-code "(s/def ::score\n  (s/and int? #(<= 0 % 100)))\n\n(s/valid? ::score 82)\n;; => true" :notes ["关键词：spec、cljs.test、边界" "测试不是最后补的文档，而是设计的一部分。"]}
   {:id "build" :level "工程" :tag "14 · 构建与发布" :title "从源码到可访问页面" :summary "shadow-cljs 把命名空间编译成浏览器 bundle，再把 dist 目录交给任意静态托管。" :kind :concept :code "shadow-cljs compile app\nshadow-cljs watch app" :exercise "写出把 app 构建成浏览器 bundle 的两条 shadow-cljs 命令。" :answer-code "shadow-cljs compile app\n;; 或开发时持续监听：\nshadow-cljs watch app\n;; 产物：dist/js/main.js" :notes ["关键词：命名空间、build、watch、REPL" "侧栏的「项目源码」就是当前项目的真实编译输入。"]}
   {:id "macros" :level "进阶" :tag "15 · 宏与读代码" :title "理解宏如何改写代码" :summary "宏在编译期把一种写法变成另一种写法；先学会读宏展开。" :kind :concept :code "(macroexpand-1 '(-> value (f x)))\n;; => (f value x)" :exercise "展开 -> 线程宏，说明它在编译期把代码改写成了什么。" :answer-code "(macroexpand-1 '(-> value (f x)))\n;; => (f value x)\n;; 宏在编译期重写代码" :notes ["关键词：quote、macroexpand、编译期" "先读懂线程宏，再考虑自己写宏。"]}
   {:id "architecture" :level "进阶" :tag "16 · 性能与架构" :title "把小函数组织成系统" :summary "不可变共享结构、memoization 和事件驱动让应用在复杂度上仍然可控。" :kind :concept :code "(defn derived-view [state]\n  (select-keys state [:lesson-id :completed]))" :exercise "从单一状态里只取需要的字段，写一个派生视图的纯函数。" :answer-code "(defn derived-view [state]\n  (select-keys state [:lesson-id :completed]))\n;; 从单一状态推导出最小视图" :notes ["关键词：架构、memoize、事件驱动" "复杂系统仍然可以从纯函数和清晰的数据流开始。"]}])

(def quiz-questions
  [{:id "q1" :question "表达式 (+ 10 (* 2 3)) 的值是多少？" :options ["16" "36" "26"] :answer "16" :hint "先算内层乘法，再算外层加法。"}
   {:id "q2" :question "(let [price 29 quantity 3] (* price quantity)) 的返回值是？" :options ["87" "29" "32"] :answer "87" :hint "let 的最后一行就是返回值。"}
   {:id "q3" :question "defn 定义的是下面哪一项？" :options ["一个具名函数" "一个可变变量" "一个 map"] :answer "一个具名函数" :hint "def 是定义，fn 是函数。"}
   {:id "q4" :question "if 会把哪些值当成假值？" :options ["nil 和 false" "0 和 false" "空字符串"] :answer "nil 和 false" :hint "除了这两个，其余值都是真值。"}
   {:id "q5" :question "读取 map 中某个键的值，最常用哪个函数？" :options ["get" "swap!" "map"] :answer "get" :hint "get 还可以带默认值参数。"}
   {:id "q6" :question "从 map 中解构出 name 字段的正确写法是？" :options ["{:keys [name]}" "[name]" "(name)"] :answer "{:keys [name]}" :hint ":keys 专门用于 map 解构。"}
   {:id "q7" :question "对集合中每个元素应用函数并得到新序列的是？" :options ["map" "assoc" "deref"] :answer "map" :hint "它把函数逐个应用到元素上。"}
   {:id "q8" :question "线程宏 -> 会把上一步结果放到调用的哪个位置？" :options ["第一个参数" "最后一个参数" "任意位置"] :answer "第一个参数" :hint "->> 才放到最后一个参数。"}
   {:id "q9" :question "读取 atom 当前值的最常见写法是？" :options ["@counter" "(swap! counter)" "(atom counter)"] :answer "@counter" :hint "@ 是 deref 的语法糖。"}
   {:id "q10" :question "go 块里从 channel 取值用哪个操作？" :options ["<!" ">!" "go!"] :answer "<!" :hint "取值为 <!，写入为 >!。"}
   {:id "q11" :question "访问 JavaScript 全局对象 window 的写法是？" :options ["js/window" "window" ":window"] :answer "js/window" :hint "js/ 前缀表示 JavaScript 命名空间。"}
   {:id "q12" :question "声明式 UI 的核心思想是？" :options ["用数据描述界面" "手动改 DOM" "到处修改全局状态"] :answer "用数据描述界面" :hint "界面是数据的函数，状态变了界面就变了。"}
   {:id "q13" :question "校验一个值是否满足 spec 用哪个函数？" :options ["s/valid?" "valid!" "spec?"] :answer "s/valid?" :hint "它返回 true 或 false。"}
   {:id "q14" :question "shadow-cljs 编译到浏览器用的 :target 是？" :options [":browser" ":node-script" ":app"] :answer ":browser" :hint ":node-script 是跑在 Node.js 里。"}
   {:id "q15" :question "宏在什么阶段执行？" :options ["编译期" "运行期" "渲染期"] :answer "编译期" :hint "所以宏能重写还没运行的代码。"}
   {:id "q16" :question "从单一状态推导视图的正确方式是？" :options ["用纯函数派生" "到处改全局变量" "每个组件各存一份状态"] :answer "用纯函数派生" :hint "数据流清晰，复杂度才可控。"}])

(def problems
  [{:id "p01" :level "入门" :title "倒数序列" :description "写一个函数 countdown，接收一个正整数 n，返回从 n 到 1 的序列。" :examples "(countdown 3)\n;; => (3 2 1)" :answer-code "(defn countdown [n]\n  (range n 0 -1))\n;; (countdown 3) => (3 2 1)"}
   {:id "p02" :level "入门" :title "平方和" :description "求 1 到 n 每个数的平方之和。" :examples "(sum-of-squares 3)\n;; => 14" :answer-code "(defn sum-of-squares [n]\n  (->> (range 1 (inc n))\n       (map #(* % %))\n       (reduce +)))"}
   {:id "p03" :level "入门" :title "去重" :description "返回一个新序列：去掉重复元素，并保持原有顺序。" :examples "(uniques [1 2 1 3 2])\n;; => (1 2 3)" :answer-code "(defn uniques [xs]\n  (distinct xs))"}
   {:id "p04" :level "入门" :title "反转" :description "把一个序列的元素顺序倒过来。" :examples "(reverse-it [1 2 3])\n;; => (3 2 1)" :answer-code "(defn reverse-it [xs]\n  (reverse xs))"}
   {:id "p05" :level "入门" :title "最大值" :description "返回序列中最大的元素，空序列返回 nil。" :examples "(max-it [3 1 4 1 5])\n;; => 5" :answer-code "(defn max-it [xs]\n  (when (seq xs)\n    (apply max xs)))"}
   {:id "p06" :level "简单" :title "奇偶分列" :description "把序列按奇偶分成两个向量，保持各自顺序。" :examples "(split-parity [1 2 3 4 5 6])\n;; => [[1 3 5] [2 4 6]]" :answer-code "(defn split-parity [xs]\n  [(filterv odd? xs)\n   (filterv even? xs)])"}
   {:id "p07" :level "简单" :title "首字母大写" :description "把一串单词的每个首字母都转成大写。" :examples "(capitalize-words [\"hello\" \"world\"])\n;; => (\"Hello\" \"World\")" :answer-code "(defn capitalize-words [words]\n  (map clojure.string/capitalize words))"}
   {:id "p08" :level "简单" :title "词频统计" :description "统计每个元素出现的次数，返回一个 map。" :examples "(frequencies-of [\"a\" \"b\" \"a\"])\n;; => {\"a\" 2, \"b\" 1}" :answer-code "(defn frequencies-of [xs]\n  (frequencies xs))"}
   {:id "p09" :level "简单" :title "取前 n 个" :description "返回序列的前 n 个元素。" :examples "(first-n 2 [10 20 30])\n;; => (10 20)" :answer-code "(defn first-n [n xs]\n  (take n xs))"}
   {:id "p10" :level "简单" :title "判断回文" :description "判断一个字符串正着读和反着读是否一样。" :examples "(palindrome? \"abba\")\n;; => true" :answer-code "(defn palindrome? [s]\n  (= s (apply str (reverse s))))"}
   {:id "p11" :level "中等" :title "拼接全部" :description "把若干序列按顺序拼接成一个序列。" :examples "(concat-all [[1 2] [3] [4 5]])\n;; => (1 2 3 4 5)" :answer-code "(defn concat-all [xss]\n  (mapcat identity xss))"}
   {:id "p12" :level "中等" :title "按长度分组" :description "把单词按长度分组，返回 {长度 [单词…]} 的 map。" :examples "(group-by-len [\"a\" \"bb\" \"ccc\" \"dd\"])\n;; => {1 [\"a\"], 2 [\"bb\" \"dd\"], 3 [\"ccc\"]}" :answer-code "(defn group-by-len [words]\n  (group-by count words))"}
   {:id "p13" :level "中等" :title "前缀累加" :description "返回每一步累加的结果序列。" :examples "(prefix-sums [1 2 3 4])\n;; => (1 3 6 10)" :answer-code "(defn prefix-sums [xs]\n  (reductions + xs))"}
   {:id "p14" :level "中等" :title "斐波那契前 n 项" :description "用 loop/recur 生成前 n 个斐波那契数。" :examples "(fib-n 6)\n;; => (0 1 1 2 3 5)" :answer-code "(defn fib-n [n]\n  (loop [a 0 b 1 acc [] i 0]\n    (if (= i n)\n      acc\n      (recur b (+ a b) (conj acc a) (inc i)))))"}
   {:id "p15" :level "中等" :title "扁平化" :description "把任意嵌套的序列展平成一层。" :examples "(flatten-all [1 [2 [3]]])\n;; => (1 2 3)" :answer-code "(defn flatten-all [xss]\n  (flatten xss))"}
   {:id "p16" :level "挑战" :title "全排列" :description "生成一个序列的所有排列组合。" :examples "(permutations [1 2 3])\n;; => ((1 2 3) (1 3 2) (2 1 3) (2 3 1) (3 1 2) (3 2 1))" :answer-code "(defn permutations [xs]\n  (if (empty? xs)\n    '(())\n    (mapcat (fn [x]\n              (map #(cons x %)\n                   (permutations (remove #{x} xs))))\n            xs)))"}
   {:id "p17" :level "挑战" :title "最长递增段" :description "求序列中严格递增的连续子序列的最长长度。" :examples "(longest-run [1 2 1 3 4 5])\n;; => 4" :answer-code "(defn longest-run [xs]\n  (loop [rest-xs xs prev nil cur 0 best 0]\n    (if (empty? rest-xs)\n      best\n      (let [x (first rest-xs)\n            cur (if (and prev (< prev x)) (inc cur) 1)]\n        (recur (rest rest-xs) x cur (max best cur))))))"}
   {:id "p18" :level "挑战" :title "筛出质数" :description "返回小于 n 的所有质数。" :examples "(primes-under 20)\n;; => (2 3 5 7 11 13 17 19)" :answer-code "(defn prime? [x]\n  (and (> x 1)\n       (every? #(pos? (mod x %))\n               (range 2 (inc (js/Math.sqrt x))))))\n\n(defn primes-under [n]\n  (filter prime? (range 2 n)))"}
   {:id "p19" :level "挑战" :title "先绑定参数" :description "用 partial 给二元函数先绑定第一个参数，得到新的单参数函数。" :examples "((partial + 10) 5)\n;; => 15" :answer-code "((partial + 10) 5)\n;; partial 把 10 固定到 + 的第一个参数"}
   {:id "p20" :level "挑战" :title "状态计数器" :description "用一个 atom 计数，连续加 5 次后读出最终值。" :examples "(count-to 5)\n;; => 5" :answer-code "(defn count-to [n]\n  (let [c (atom 0)]\n    (dotimes [_ n]\n      (swap! c inc))\n    @c))"}])

(def storage-key "cljs-learning-progress")

(def default-playground
  {:branch-score "82"
   :seq-items "clj, cljs, edn"
   :counter 0
   :name "Mia"
   :role "探索者"
   :quiz-answers {}
   :revealed []})

(def default-state
  {:view "lesson"
   :lesson-id "values"
   :completed []
   :solved []
   :nav-open false
   :playground default-playground
   :source-code ""
   :source-status "loading"})

(defonce app-state (atom default-state))
(defonce root-node (atom nil))

(defn escape-html
  "转义用户输入，避免它被当成 HTML 解析。"
  [value]
  (-> (str (or value ""))
      (str/replace "&" "&amp;")
      (str/replace "<" "&lt;")
      (str/replace ">" "&gt;")
      (str/replace "\"" "&quot;")
      (str/replace "'" "&#39;")))

(defn lesson-by-id
  "根据 lesson id 找到当前课程。"
  [lesson-id]
  (first (filter #(= lesson-id (:id %)) lessons)))

(defn completed?
  "判断某一课是否已经完成。"
  [state lesson-id]
  (some #{lesson-id} (:completed state)))

(defn quiz-score
  "根据当前答案计算答对数量。"
  [state]
  (count
   (filter
    (fn [{:keys [id answer]}]
      (= answer (get-in state [:playground :quiz-answers id])))
    quiz-questions)))

(defn total-points []
  (+ (count lessons) (count quiz-questions) (count problems)))

(defn lesson-completed-count
  "统计已经完成的课程数量。"
  [state]
  (count (filter #(completed? state (:id %)) lessons)))

(declare solved?)

(defn problems-solved-count
  "统计已经完成的题目数量。"
  [state]
  (count (filter #(solved? state (:id %)) problems)))

(defn total-score
  "课程、测验与题库三部分的完成数合在一起。"
  [state]
  (+ (lesson-completed-count state) (quiz-score state) (problems-solved-count state)))

(defn progress-percent
  "将总分换算成百分比。"
  [state]
  (js/Math.round (* 100 (/ (total-score state) (total-points)))))

(defn load-state
  "从浏览器本地存储读取上次学习进度。"
  []
  (try
    (if-let [raw (.getItem js/localStorage storage-key)]
      (let [parsed (js->clj (.parse js/JSON raw) :keywordize-keys true)
            completed (vec (or (:completed parsed) []))
            solved (vec (or (:solved parsed) []))
            playground (merge default-playground (:playground parsed))]
        (-> default-state
            (merge parsed)
            (assoc :completed completed)
            (assoc :solved solved)
            (assoc :playground playground)))
      default-state)
    (catch :default _
      default-state)))

(defn save-state!
  "把当前状态保存回浏览器，源码本身不写入进度存储。"
  [state]
  (let [persisted (dissoc state :source-code :source-status)]
    (.setItem js/localStorage storage-key (.stringify js/JSON (clj->js persisted)))))

(defn mark-completed!
  "将当前课程标记为已完成。"
  [lesson-id]
  (swap! app-state update :completed (fn [items] (->> (conj (vec items) lesson-id) distinct vec))))

(defn quiz-answer!
  "保存某道题的答案，答对数量由 quiz-score 计算。"
  [question-id answer]
  (swap! app-state assoc-in [:playground :quiz-answers question-id] answer))

(defn branch-result [score]
  (if (>= score 60)
    {:label "通过" :tone "success" :description "if 表达式直接返回了“通过”这个值。"}
    {:label "继续加油" :tone "warning" :description "分数还没到线，if 会走到另一条分支。"}))

(defn seq-result [raw-text]
  (let [items (->> (str/split raw-text #",")
                   (map str/trim)
                   (remove str/blank?))
        normalized (map str/upper-case items)]
    {:items normalized
     :count (count normalized)
     :empty? (empty? normalized)}))

(defn destructure-result [name role]
  {:greeting (str name "，欢迎继续学习 ClojureScript！")
   :sentence (str "在解构里，我们可以直接拿到 " name " 和 " role "。")})

(defn progress-summary [state]
  (let [lessons-done (lesson-completed-count state)
        quiz-correct (quiz-score state)
        problems-done (problems-solved-count state)]
    {:lessons-done lessons-done
     :lessons-total (count lessons)
     :quiz-correct quiz-correct
     :quiz-total (count quiz-questions)
     :problems-done problems-done
     :problems-total (count problems)
     :percent (progress-percent state)}))

(defn lesson-index
  "返回某课在课程列表中的下标。"
  [lesson]
  (first (keep-indexed (fn [index item] (when (= (:id lesson) (:id item)) index)) lessons)))

(defn lesson-number
  "把下标转成两位数字的课号。"
  [index]
  (if (< index 9) (str "0" (inc index)) (str (inc index))))

(defn chapter-groups []
  (partition-by :level lessons))

(defn question-for-lesson
  "找到与当前课程对应的小测。"
  [lesson]
  (nth quiz-questions (lesson-index lesson) nil))

(defn toggle-completed!
  "切换某课完成状态。"
  [lesson-id]
  (swap! app-state update :completed
         (fn [items]
           (if (some #{lesson-id} items)
             (vec (remove #{lesson-id} items))
             (vec (conj (vec items) lesson-id))))))

(defn revealed?
  "判断某课或某题的答案代码是否已经展开。"
  [state lesson-id]
  (some #{lesson-id} (get-in state [:playground :revealed])))

(defn toggle-revealed!
  "展开或收起某课或某题的答案代码。"
  [lesson-id]
  (swap! app-state update-in [:playground :revealed]
         (fn [items]
           (if (some #{lesson-id} items)
             (vec (remove #{lesson-id} items))
             (vec (conj (vec items) lesson-id))))))

(defn solved?
  "判断某题是否已经标记完成。"
  [state problem-id]
  (some #{problem-id} (:solved state)))

(defn toggle-solved!
  "切换某题的完成状态。"
  [problem-id]
  (swap! app-state update :solved
         (fn [items]
           (if (some #{problem-id} items)
             (vec (remove #{problem-id} items))
             (vec (conj (vec items) problem-id))))))

(defn problem-groups []
  (partition-by :level problems))

(defn scroll-to-top!
  "切换课程后回到页面顶部。"
  []
  (.scrollTo js/window #js {:top 0 :behavior "smooth"}))

(defn chapter-item-html [state index lesson]
  (let [active (and (= "lesson" (:view state)) (= (:lesson-id state) (:id lesson)))
        done (completed? state (:id lesson))]
    (str "<button type='button' class='chapter-item" (when active " active") (when done " done") "'"
         " data-action='select-lesson' data-lesson='" (escape-html (:id lesson)) "'"
         " aria-current='" (if active "true" "false") "'>"
         "<span class='chapter-num'>" (lesson-number index) "</span>"
         "<span class='chapter-title'>" (escape-html (:title lesson)) "</span>"
         (when done "<span class='chapter-check' aria-label='已完成'>✓</span>")
         "</button>")))

(defn chapter-group-html [state group]
  (let [level (:level (first group))
        offset (lesson-index (first group))
        done-count (count (filter #(completed? state (:id %)) group))]
    (str "<section class='chapter-group'>"
         "<header class='chapter-head'>"
         "<h3>" (escape-html level) "</h3>"
         "<span>" done-count " / " (count group) "</span>"
         "</header>"
         "<nav class='chapter-list' aria-label='" (escape-html level) "'>"
         (str/join "" (map-indexed (fn [local lesson] (chapter-item-html state (+ offset local) lesson)) group))
         "</nav>"
         "</section>")))

(defn render-project-nav [state]
  (let [active (= "source" (:view state))]
    (str "<section class='chapter-group'>"
         "<header class='chapter-head'>"
         "<h3>项目</h3>"
         "<span>源码</span>"
         "</header>"
         "<nav class='chapter-list' aria-label='项目'>"
         "<button type='button' class='chapter-item" (when active " active") "' data-action='select-source'"
         " aria-current='" (if active "true" "false") "'>"
         "<span class='chapter-num'>&lt;/&gt;</span>"
         "<span class='chapter-title'>项目源码</span>"
         "</button>"
         "</nav>"
         "</section>")))

(defn render-practice-nav [state]
  (let [active (= "practice" (:view state))
        done (problems-solved-count state)]
    (str "<section class='chapter-group'>"
         "<header class='chapter-head'>"
         "<h3>练习场</h3>"
         "<span>" done " / " (count problems) "</span>"
         "</header>"
         "<nav class='chapter-list' aria-label='练习场'>"
         "<button type='button' class='chapter-item" (when active " active") "' data-action='select-practice'"
         " aria-current='" (if active "true" "false") "'>"
         "<span class='chapter-num'>Σ</span>"
         "<span class='chapter-title'>题库 · 入门到挑战</span>"
         "</button>"
         "</nav>"
         "</section>")))

(defn lesson-notes-html [notes]
  (str/join "" (for [note notes] (str "<li>" (escape-html note) "</li>"))))

(defn lesson-code-html [code]
  (str "<figure class='code-frame'>"
       "<figcaption class='code-bar'><span class='code-dot' aria-hidden='true'></span><span>clojure</span></figcaption>"
       "<pre class='code-block'><code>" (escape-html code) "</code></pre>"
       "</figure>"))

(defn exercise-prompt-html [lesson]
  (str "<p class='exercise-prompt'>" (escape-html (:exercise lesson)) "</p>"))

(defn render-branch [state]
  (let [score-text (get-in state [:playground :branch-score])
        score (js/parseInt score-text 10)
        safe-score (if (js/Number.isNaN score) 0 score)
        result (branch-result safe-score)]
    (str "<div class='exercise-grid'>"
         "<label class='field'>"
         "<span>输入分数</span>"
         "<input type='number' min='0' max='100' value='" (escape-html score-text) "' data-field='branch-score' data-lesson='branch' />"
         "</label>"
         "<div class='result-card " (:tone result) "'>"
         "<strong>" (:label result) "</strong>"
         "<p>" (:description result) "</p>"
         "</div>"
         "</div>")))

(defn render-seq [state]
  (let [raw (get-in state [:playground :seq-items])
        result (seq-result raw)]
    (str "<div class='exercise-grid'>"
         "<label class='field'>"
         "<span>输入逗号分隔的标签</span>"
         "<input type='text' value='" (escape-html raw) "' data-field='seq-items' data-lesson='seq' />"
         "</label>"
         "<div class='result-card neutral'>"
         (if (:empty? result)
           "<strong>还没有内容</strong><p>试着输入几个词，页面会帮你 map 成向量。</p>"
           (str "<strong>处理结果</strong><p>" (escape-html (pr-str (vec (:items result)))) "</p><small>共 " (:count result) " 项</small>"))
         "</div>"
         "</div>")))

(defn render-atom [state]
  (let [counter (get-in state [:playground :counter])]
    (str "<div class='exercise-grid'>"
         "<div class='counter-box'>"
         "<span>当前计数</span>"
         "<strong>" counter "</strong>"
         "<p>点击按钮会调用 swap!，把 atom 的值加一。</p>"
         "</div>"
         "<div class='counter-actions'>"
         "<button type='button' class='primary' data-action='inc-counter' data-lesson='atom'>+1</button>"
         "<button type='button' class='ghost' data-action='reset-counter' data-lesson='atom'>重置</button>"
         "</div>"
         "</div>")))

(defn render-destructure [state]
  (let [name (get-in state [:playground :name])
        role (get-in state [:playground :role])
        result (destructure-result name role)]
    (str "<div class='exercise-grid'>"
         "<label class='field'>"
         "<span>名字</span>"
         "<input type='text' value='" (escape-html name) "' data-field='name' data-lesson='destructure' />"
         "</label>"
         "<label class='field'>"
         "<span>身份</span>"
         "<input type='text' value='" (escape-html role) "' data-field='role' data-lesson='destructure' />"
         "</label>"
         "<div class='result-card success'>"
         "<strong>" (escape-html (:greeting result)) "</strong>"
         "<p>" (escape-html (:sentence result)) "</p>"
         "</div>"
         "</div>")))

(defn render-concept [state lesson]
  (let [lesson-id (:id lesson)
        open? (revealed? state lesson-id)]
    (str "<div class='challenge'>"
         "<div class='challenge-copy'>"
         "<span class='runner-label'>先思考，再对照</span>"
         "<p>" (escape-html (:exercise lesson)) "</p>"
         "</div>"
         (if open?
           (str "<button type='button' class='ghost' data-action='reveal-answer' data-lesson='" lesson-id "' aria-expanded='true'>收起答案</button>")
           (str "<button type='button' class='primary' data-action='reveal-answer' data-lesson='" lesson-id "' aria-expanded='false'>查看真实代码</button>"))
         (when open?
           (str "<div class='answer-panel'>"
                "<span class='answer-label'>参考实现</span>"
                (lesson-code-html (:answer-code lesson))
                "</div>"))
         "</div>")))

(defn render-exercise [state lesson]
  (case (:kind lesson)
    :branch (str (exercise-prompt-html lesson) (render-branch state))
    :seq (str (exercise-prompt-html lesson) (render-seq state))
    :atom (str (exercise-prompt-html lesson) (render-atom state))
    :destructure (str (exercise-prompt-html lesson) (render-destructure state))
    (render-concept state lesson)))

(defn source-lines-html [source]
  (if (str/blank? source)
    "<div class='source-empty'>正在读取编译前源码……</div>"
    (str/join "" (map-indexed (fn [index line]
                                 (str "<div class='source-line'><span class='line-no'>" (inc index) "</span><code>" (escape-html line) "</code></div>"))
                               (str/split source #"\n" -1)))))

(defn render-problem-card [state problem]
  (let [done (solved? state (:id problem))
        open? (revealed? state (:id problem))]
    (str "<article class='problem-card'>"
         "<header class='problem-head'>"
         "<div class='problem-title'>"
         "<span class='problem-level'>" (escape-html (:level problem)) "</span>"
         "<h3>" (escape-html (:title problem)) "</h3>"
         "</div>"
         "<button type='button' class='solve-toggle" (when done " done") "' data-action='solve-problem' data-problem='" (:id problem) "'>"
         (if done "✓ 已完成" "○ 标记完成")
         "</button>"
         "</header>"
         "<p class='problem-desc'>" (escape-html (:description problem)) "</p>"
         "<div class='problem-examples'>"
         "<span class='answer-label'>示例</span>"
         (lesson-code-html (:examples problem))
         "</div>"
         "<div class='problem-actions'>"
         (if open?
           (str "<button type='button' class='ghost' data-action='reveal-answer' data-problem='" (:id problem) "' aria-expanded='true'>收起答案</button>")
           (str "<button type='button' class='primary' data-action='reveal-answer' data-problem='" (:id problem) "' aria-expanded='false'>查看参考实现</button>"))
         "</div>"
         (when open?
           (str "<div class='answer-panel'>"
                "<span class='answer-label'>参考实现</span>"
                (lesson-code-html (:answer-code problem))
                "</div>"))
         "</article>")))

(defn render-problem-group [state group]
  (let [level (:level (first group))
        done (count (filter #(solved? state (:id %)) group))]
    (str "<section class='lesson-step'>"
         "<div class='panel-head'>"
         "<h2 class='step-title'>" (escape-html level) "</h2>"
         "<span class='panel-hint'>" done " / " (count group) "</span>"
         "</div>"
         "<div class='problem-list'>"
         (str/join "" (map #(render-problem-card state %) group))
         "</div>"
         "</section>")))

(defn render-practice-view [state]
  (let [done (problems-solved-count state)
        total (count problems)]
    (str "<article class='lesson practice'>"
         "<header class='lesson-head'>"
         "<div class='breadcrumb'>"
         "<span>练习场</span>"
         "<span class='crumb-sep' aria-hidden='true'>/</span>"
         "<span>" done " / " total " 题</span>"
         "</div>"
         "<h1>题库：从入门到挑战</h1>"
         "<p class='lead'>这里一共 " total " 道原创题，题型参考 4Clojure 和 Clojure Koans：先读题、想思路，再看参考实现，最后标记完成。</p>"
         "</header>"
         (str/join "" (map #(render-problem-group state %) (problem-groups)))
         "<p class='practice-credit'>题型参考 <a href='https://github.com/oxalorg/4ever-clojure' target='_blank' rel='noopener'>4ever-clojure</a> 与 <a href='https://github.com/functional-koans/clojure-koans' target='_blank' rel='noopener'>Clojure Koans</a>，题目文本均为原创。</p>"
         "</article>")))

(defn render-source-viewer [state]
  (str "<div class='source-viewer'>"
       "<div class='source-meta'>"
       "<span>src/main/cljs_learning/app.cljs</span>"
       "<span>" (if (= "loading" (:source-status state)) "读取中" "可阅读") "</span>"
       "<button type='button' class='ghost compact' data-action='copy-source'>复制源码</button>"
       "</div>"
       "<pre class='source-block'>" (source-lines-html (:source-code state)) "</pre>"
       "</div>"))

(defn render-source-lesson [state]
  (str "<article class='lesson source-lesson'>"
       "<header class='lesson-head'>"
       "<div class='breadcrumb'>"
       "<span>项目</span>"
       "<span class='crumb-sep' aria-hidden='true'>/</span>"
       "<span>源码</span>"
       "</div>"
       "<h1>这整个网页就是用 ClojureScript 写的</h1>"
       "<p class='lead'>下面是编译前的真实源码。你可以从课程、状态、事件处理一路对照到这个文件，看看 16 课里出现过的每一个函数。</p>"
       "</header>"
       (render-source-viewer state)
       "<nav class='lesson-nav' aria-label='源码导航'>"
       "<button type='button' class='nav-card prev' data-action='back-to-course'>"
       "<span class='nav-dir'>← 回到课程</span>"
       "<strong>继续学习最后一课</strong>"
       "</button>"
       "<span class='nav-spacer'></span>"
       "</nav>"
       "</article>"))

(declare render-lesson-detail render-quiz-for-lesson)

(defn render-main-view [state]
  (case (:view state)
    "source" (render-source-lesson state)
    "practice" (render-practice-view state)
    (render-lesson-detail state)))

(defn render-lesson-nav [state]
  (let [index (lesson-index (lesson-by-id (:lesson-id state)))
        prev-lesson (nth lessons (dec index) nil)
        next-lesson (nth lessons (inc index) nil)]
    (str "<nav class='lesson-nav' aria-label='课程导航'>"
         (if prev-lesson
           (str "<button type='button' class='nav-card prev' data-action='prev-lesson'>"
                "<span class='nav-dir'>← 上一课</span>"
                "<strong>" (escape-html (:title prev-lesson)) "</strong>"
                "</button>")
           "<span class='nav-spacer'></span>")
         (if next-lesson
           (str "<button type='button' class='nav-card next' data-action='next-lesson'>"
                "<span class='nav-dir'>下一课 →</span>"
                "<strong>" (escape-html (:title next-lesson)) "</strong>"
                "</button>")
           (str "<button type='button' class='nav-card next' data-action='select-source'>"
                "<span class='nav-dir'>项目源码 →</span>"
                "<strong>查看这页的完整源码</strong>"
                "</button>"))
         "</nav>")))

(defn render-lesson-detail [state]
  (let [lesson (lesson-by-id (:lesson-id state))
        index (lesson-index lesson)
        done (completed? state (:id lesson))]
    (str "<article class='lesson'>"
         "<header class='lesson-head'>"
         "<div class='breadcrumb'>"
         "<span>" (escape-html (:level lesson)) "</span>"
         "<span class='crumb-sep' aria-hidden='true'>/</span>"
         "<span>第 " (lesson-number index) " / " (count lessons) " 课</span>"
         "</div>"
         "<h1>" (escape-html (:title lesson)) "</h1>"
         "<p class='lead'>" (escape-html (:summary lesson)) "</p>"
         "<div class='lesson-tools'>"
         "<button type='button' class='complete-toggle" (when done " done") "' data-action='toggle-complete' data-lesson='" (:id lesson) "'>"
         (if done "✓ 已完成" "○ 标记完成")
         "</button>"
         "</div>"
         "</header>"
         "<div class='lesson-body'>"
         "<section class='lesson-step'>"
         "<h2 class='step-title'>示例</h2>"
         (lesson-code-html (:code lesson))
         "</section>"
         "<section class='lesson-step'>"
         "<h2 class='step-title'>要点</h2>"
         "<ul class='note-list'>" (lesson-notes-html (:notes lesson)) "</ul>"
         "</section>"
         "<section class='lesson-step'>"
         "<div class='panel-head'>"
         "<h2 class='step-title'>动手练习</h2>"
         "<span class='panel-hint'>输入会自动保存</span>"
         "</div>"
         "<div class='exercise-panel'>" (render-exercise state lesson) "</div>"
         "</section>"
         (render-quiz-for-lesson state lesson)
         "</div>"
         (render-lesson-nav state)
         "</article>")))

(defn render-quiz-option [state question option]
  (let [selected (get-in state [:playground :quiz-answers (:id question)])
        correct? (= option (:answer question))
        chosen? (= option selected)
        class-list (str "quiz-option"
                        (when chosen? " selected")
                        (when chosen? (if correct? " correct" " wrong")))
        label (if chosen?
                (if correct? "✓ 选对了" "✕ 再想想")
                option)]
    (str "<button type='button' class='" class-list "' data-action='quiz-answer' data-question='" (:id question) "' data-answer='" (escape-html option) "'>"
         (escape-html label)
         "</button>")))

(defn render-quiz-for-lesson [state lesson]
  (if-let [question (question-for-lesson lesson)]
    (let [selected (get-in state [:playground :quiz-answers (:id question)])
          correct? (= selected (:answer question))
          answered? (contains? (get-in state [:playground :quiz-answers]) (:id question))]
      (str "<section class='lesson-step'>"
           "<div class='panel-head'>"
           "<h2 class='step-title'>本课测验</h2>"
           "<span class='panel-hint'>答对会计入进度</span>"
           "</div>"
           "<div class='quiz-panel'>"
           "<p class='quiz-question'>" (escape-html (:question question)) "</p>"
           "<div class='quiz-options'>"
           (str/join "" (map #(render-quiz-option state question %) (:options question)))
           "</div>"
           (when answered?
             (str "<p class='quiz-hint " (if correct? "good" "warn") "'>"
                  (if correct? "✓ 答对了，" "提示：") (escape-html (:hint question)) "</p>"))
           "</div>"
           "</section>"))
    ""))

(defn render-topbar-progress [state]
  (let [{:keys [lessons-done quiz-correct problems-done percent]} (progress-summary state)]
    (str "<div class='topbar-progress' role='status'>"
         "<div class='progress-track' aria-hidden='true'><span style='width:" percent "%'></span></div>"
         "<span class='progress-text'>课程 " lessons-done "/" (count lessons) " · 测验 " quiz-correct "/" (count quiz-questions) " · 题库 " problems-done "/" (count problems) "</span>"
         "</div>")))

(defn render-shell [state]
  (str "<a class='skip-link' href='#lesson-content'>跳到正文</a>"
       "<div class='site" (when (:nav-open state) " nav-open") "'>"
       "<header class='topbar'>"
       "<div class='topbar-inner'>"
       "<button type='button' class='icon-btn menu-btn' data-action='toggle-nav'"
       " aria-label='" (if (:nav-open state) "关闭课程目录" "打开课程目录") "' aria-expanded='" (if (:nav-open state) "true" "false") "'>"
       "<span class='menu-icon' aria-hidden='true'></span>"
       "</button>"
       "<div class='brand-block'>"
       "<span class='brand-mark' aria-hidden='true'>λ</span>"
       "<div class='brand-text'>"
       "<span class='brand'>ClojureScript 自学站</span>"
       "<span class='brand-sub'>从基础到进阶的互动教程</span>"
       "</div>"
       "</div>"
       (render-topbar-progress state)
       "<div class='topbar-actions'>"
       "<button type='button' class='ghost compact' data-action='reset-all'>重置进度</button>"
       "</div>"
       "</div>"
       "</header>"
       "<div class='nav-backdrop' data-action='close-nav' aria-hidden='true'></div>"
       "<div class='shell-grid'>"
       "<aside class='sidebar' id='course-nav' aria-label='课程目录'>"
       "<div class='sidebar-head'>"
       "<span class='section-label'>课程目录</span>"
       "<p>16 课 · 基础 → 核心 → 浏览器 → 工程 → 进阶</p>"
       "</div>"
       (str/join "" (map #(chapter-group-html state %) (chapter-groups)))
       (render-project-nav state)
       (render-practice-nav state)
       "</aside>"
       "<main class='main-col' id='lesson-content'>"
       (render-main-view state)
       "</main>"
       "</div>"
       "<footer class='site-footer'>"
       "<span>用 ClojureScript 编写 · shadow-cljs 构建</span>"
       "<span>学习进度保存在本机</span>"
       "</footer>"
       "</div>"))

(defn render!
  "把当前状态重新绘制到页面。"
  []
  (when-let [node @root-node]
    (set! (.-innerHTML node) (render-shell @app-state))))

(defn update-state!
  "修改状态后自动保存并刷新页面。"
  [f & args]
  (apply swap! app-state f args)
  nil)

(defn closest-action-target [event]
  (some-> event .-target (.closest "[data-action]")))

(defn closest-field-target [event]
  (some-> event .-target (.closest "[data-field]")))

(defn handle-click!
  "统一处理所有按钮点击。"
  [event]
  (when-let [target (closest-action-target event)]
    (let [dataset (.-dataset target)
          action (aget dataset "action")
          lesson-id (aget dataset "lesson")
          problem-id (aget dataset "problem")
          question-id (aget dataset "question")
          answer (aget dataset "answer")]
      (case action
        "toggle-nav"
        (do
          (swap! app-state update :nav-open not)
          (render!))

        "close-nav"
        (do
          (swap! app-state assoc :nav-open false)
          (render!))

        "select-lesson"
        (do
          (swap! app-state assoc :view "lesson" :lesson-id lesson-id :nav-open false)
          (render!)
          (scroll-to-top!))

        "select-source"
        (do
          (swap! app-state assoc :view "source" :nav-open false)
          (render!)
          (scroll-to-top!))

        "select-practice"
        (do
          (swap! app-state assoc :view "practice" :nav-open false)
          (render!)
          (scroll-to-top!))

        "solve-problem"
        (do
          (toggle-solved! problem-id)
          (render!))

        "back-to-course"
        (do
          (swap! app-state assoc :view "lesson")
          (render!)
          (scroll-to-top!))

        "prev-lesson"
        (let [index (lesson-index (lesson-by-id (:lesson-id @app-state)))
              previous (nth lessons (dec index) nil)]
          (when previous
            (swap! app-state assoc :lesson-id (:id previous))
            (render!)
            (scroll-to-top!)))

        "next-lesson"
        (let [index (lesson-index (lesson-by-id (:lesson-id @app-state)))
              following (nth lessons (inc index) nil)]
          (when following
            (mark-completed! (:lesson-id @app-state))
            (swap! app-state assoc :lesson-id (:id following))
            (render!)
            (scroll-to-top!)))

        "toggle-complete"
        (do
          (toggle-completed! lesson-id)
          (render!))

        "inc-counter"
        (do
          (swap! app-state update-in [:playground :counter] inc)
          (mark-completed! "atom")
          (render!))

        "reset-counter"
        (do
          (swap! app-state assoc-in [:playground :counter] 0)
          (render!))

        "quiz-answer"
        (let [lesson (lesson-by-id (:lesson-id @app-state))
              question (question-for-lesson lesson)]
          (quiz-answer! question-id answer)
          (when (and question (= answer (:answer question)))
            (mark-completed! (:id lesson)))
          (render!))

        "reveal-answer"
        (do
          (toggle-revealed! (or problem-id lesson-id))
          (render!))

        "copy-source"
        (let [source (:source-code @app-state)]
          (if (and (exists? js/navigator.clipboard) (not (str/blank? source)))
            (-> (.writeText js/navigator.clipboard source)
                (.then (fn [] (js/alert "源码已复制，可以粘贴到编辑器里阅读。")))
                (.catch (fn [_] (js/alert "自动复制失败，请手动选中源码复制。"))))
            (js/alert "源码还在读取中，请稍后再试。")))

        "reset-all"
        (do
          (reset! app-state default-state)
          (.removeItem js/localStorage storage-key)
          (render!))

        nil))))

(defn restore-input-focus!
  "输入重绘后恢复焦点，避免每敲一个字就丢失光标。"
  [field value]
  (when-let [input (.querySelector js/document (str "[data-field='" field "']"))]
    (.focus input)
    (let [end (count value)]
      (try (.setSelectionRange input end end) (catch :default _ nil)))))

(defn handle-input!
  "统一处理输入框变化，并保持焦点不丢失。"
  [event]
  (when-let [target (closest-field-target event)]
    (let [dataset (.-dataset target)
          field (aget dataset "field")
          value (.-value target)]
      (case field
        "branch-score" (swap! app-state assoc-in [:playground :branch-score] value)
        "seq-items" (swap! app-state assoc-in [:playground :seq-items] value)
        "name" (swap! app-state assoc-in [:playground :name] value)
        "role" (swap! app-state assoc-in [:playground :role] value)
        nil)
      (render!)
      (restore-input-focus! field value))))

(defn persist!
  "监听页面状态变化，并写入本地存储。"
  [_ _ _ new-state]
  (save-state! new-state)
  (render!))

(defn load-source!
  "读取随构建产物一起发布的编译前源码。"
  []
  (-> (js/fetch "./dist/source/cljs_learning/app.cljs.txt")
      (.then (fn [response]
               (if (.-ok response)
                 (.text response)
                 (throw (js/Error. "source unavailable")))))
      (.then (fn [source]
               (swap! app-state assoc :source-code source :source-status "loaded")))
      (.catch (fn [_]
                (swap! app-state assoc :source-status "error")))))

(defn mount!
  "初始化页面事件和初始渲染。"
  []
  (let [node (.getElementById js/document "app")]
    (reset! root-node node)
    (add-watch app-state :persist persist!)
    (.addEventListener node "click" handle-click!)
    (.addEventListener node "input" handle-input!)
    (swap! app-state merge (load-state))
    (render!)
    (load-source!)))

(defn main
  "shadow-cljs 的页面入口。"
  []
  (mount!))
