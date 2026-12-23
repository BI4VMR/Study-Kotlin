/* Static dialog content for 南京赛维柯生物.
   Consumed by js/main.js — keeps the interaction engine free of long copy. */
(function () {
  'use strict';

  window.SAVIK_MODAL_CONTENT = {
    about: {
      kicker: '关于南京赛维柯生物',
      title: 'AI 赋能蛋白设计，数据驱动生命科学',
      html: `
        <p class="modal-text">南京赛维柯生物专注于 AI 与计算结构生物学驱动的生物大分子设计与药物发现，围绕蛋白、化合物、核酸、抗体与多肽等研究对象，提供从筛选、从头设计、优化改造到模拟分析与性质预测的全链条计算服务。</p>
        <p class="modal-text">我们依托主流分子模拟平台、深度学习结构预测与生成式分子设计方法，将复杂体系转化为可解释的计算结果，并交付标准化数据、高质量可视化图像与完整技术报告。</p>
        <ul class="modal-list">
          <li><strong>六大服务类别：</strong>筛选类、从头设计类、优化改造类、模拟分析类、分子对接类与性质预测类。</li>
          <li><strong>主流计算平台：</strong>AutoDock Vina、AlphaFold3、HDock、GROMACS、Amber、MegaDock 等。</li>
          <li><strong>标准化交付：</strong>结果文件、2D/3D 可视化图、关键位点清单与完整技术报告。</li>
        </ul>
        <p class="modal-note">项目经理：赛维柯-晴天 · 联系方式：18014734395</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#services" data-scroll="services">查看服务与产品</a>
          <a class="btn btn-ghost" href="#contact" data-scroll="contact">联系我们</a>
        </div>`
    },

    'service-docking': {
      kicker: '核心服务 · 分子对接',
      title: '分子对接',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-docking.webp" width="1200" height="750" alt="分子对接流程示意图"></figure>
        <p class="modal-meta"><strong>平台：</strong>AutoDock Vina · AlphaFold3 · HDock ｜ <strong>对象：</strong>蛋白–小分子 · 蛋白–蛋白 · 蛋白–多肽</p>
        <p class="modal-text">基于主流分子模拟平台与成熟建模流程，对蛋白–小分子、蛋白–蛋白及蛋白–多肽等体系进行高精度结合模式预测。服务涵盖受体与配体结构预处理、结合口袋识别、对接参数优化，并对结合能、关键作用残基及相互作用网络进行系统分析。</p>
        <ul class="modal-list">
          <li>蛋白–化合物对接、蛋白–蛋白对接、蛋白–短肽对接</li>
          <li>蛋白–核酸对接、蛋白–金属离子对接、抗原–抗体对接</li>
          <li>结合口袋识别、对接参数优化与结合能评估</li>
          <li>关键作用残基及相互作用网络分析</li>
        </ul>
        <p class="modal-note"><strong>交付内容：</strong>标准化对接结果文件、高质量 2D/3D 可视化图像、结合能与关键残基分析及完整技术报告，为先导化合物筛选、靶点机制研究及结构优化提供可靠支撑。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询分子对接</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-screening': {
      kicker: '核心服务 · 化合物虚拟筛选',
      title: '化合物虚拟筛选',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-screening.webp" width="1200" height="750" alt="化合物虚拟筛选与新药研发流程图"></figure>
        <p class="modal-meta"><strong>平台：</strong>AutoDock Vina · AlphaFold · PyMOL · GROMACS</p>
        <p class="modal-text">虚拟筛选服务基于结构生物学与计算机辅助药物设计（CADD）技术，以靶标蛋白三维结构为核心，结合高通量分子对接与智能筛选算法，对大规模化合物库进行系统化计算分析。</p>
        <p class="modal-text">服务集成 AutoDock Vina、AlphaFold、PyMOL、GROMACS 等主流计算平台，对蛋白结构和化合物库进行标准化预处理与质量优化，通过模拟小分子与靶点之间的结合模式与作用能量，从海量候选分子中快速筛选具有潜在活性和成药潜力的优选化合物。</p>
        <ul class="modal-list">
          <li>靶标蛋白结构准备、口袋分析与标准化预处理</li>
          <li>化合物库质量优化与大规模高通量分子对接</li>
          <li>结合模式、结合能评估与优选化合物排序</li>
          <li>提供 9 个专业化化合物库，合计 120,175 个化合物</li>
        </ul>
        <p class="modal-note"><strong>交付内容：</strong>筛选结果数据、优选化合物列表、结合模式可视化图及技术报告，为实验验证与结构优化提供可靠依据。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询虚拟筛选</a>
          <a class="btn btn-ghost" href="#libraries" data-scroll="libraries">查看化合物库</a>
        </div>`
    },

    'service-md': {
      kicker: '核心服务 · 分子动力学模拟',
      title: '分子动力学模拟（蛋白–配体 / 蛋白–蛋白）',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-md.webp" width="1200" height="750" alt="蛋白–配体结合口袋静电势表面模型"></figure>
        <p class="modal-meta"><strong>平台：</strong>GROMACS · Amber ｜ <strong>力场：</strong>CHARMM36 · AMBER ff</p>
        <p class="modal-text">基于主流分子动力学模拟平台与成熟力场体系，对蛋白–配体及蛋白–蛋白复合物进行高精度原子级模拟分析，系统评估分子结合稳定性与作用机制。</p>
        <p class="modal-text">服务涵盖体系构建、结构优化、长时间尺度模拟及多维度动力学分析，并支持根据研究目标进行个性化方案设计与参数优化，满足不同课题在精度、效率与规模方面的多样化需求。</p>
        <ul class="modal-list">
          <li>体系构建、结构优化与长时间尺度模拟</li>
          <li>RMSD、RMSF、氢键、SASA、PCA 等关键指标分析</li>
          <li>结合自由能计算与作用机制解析</li>
          <li>个性化方案设计与参数优化</li>
        </ul>
        <p class="modal-note"><strong>交付内容：</strong>标准化模拟数据、高质量分析图表及完整技术报告，为药物筛选、作用机制研究及分子优化提供可靠依据。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询分子动力学模拟</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-network': {
      kicker: '核心服务 · 网络药理/毒理学',
      title: '网络药理与毒理学',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-network.webp" width="1200" height="750" alt="网络药理学多层级调控网络示意图"></figure>
        <p class="modal-meta"><strong>数据资源：</strong>TCGA · GEO · STRING · DrugBank 等公开数据库与自有数据资源</p>
        <p class="modal-text">网络药理学与网络毒理学服务基于系统生物学与多组学整合分析理念，构建“药物–靶点–通路–疾病”或“化合物–靶蛋白–信号网络–毒性表型”多层级调控网络模型。</p>
        <p class="modal-text">通过差异表达分析、PPI 网络构建、核心靶点筛选（拓扑参数分析）、GO/KEGG 富集分析及分子对接验证等手段，系统解析候选化合物的作用机制与潜在安全风险。</p>
        <ul class="modal-list">
          <li>中药活性成分筛选、新药机制研究与药物再定位分析</li>
          <li>心、肝、肾毒性预测与毒性通路调控机制解析</li>
          <li>PPI 网络构建、核心靶点拓扑筛选与富集分析</li>
          <li>分子对接验证与多层级网络整合</li>
        </ul>
        <p class="modal-note"><strong>交付内容：</strong>标准化分析流程、可发表级网络图与通路图、关键靶点清单及完整技术报告，为课题申报、论文发表及研发决策提供可靠的数据支持。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询网络药理/毒理学</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-leadopt': {
      kicker: '核心服务 · 先导化合物优化',
      title: '先导化合物优化',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-leadopt.webp" width="1200" height="750" alt="先导化合物 AI 分子设计优化流程图"></figure>
        <p class="modal-meta"><strong>方法：</strong>AI 分子设计 · 生成式模型 · 分子对接 · 理化性质评估 · ADMET 预测</p>
        <p class="modal-text">先导化合物优化是药物研发中将初始活性分子进一步提升为高质量候选药物的重要阶段。本服务基于 AI 分子设计与计算化学方法，对已有先导化合物进行结构优化。</p>
        <p class="modal-text">首先通过分子数据库（如 ChEMBL）进行相似性与骨架分析，构建训练数据，并利用生成式模型对分子进行骨架替换、片段修饰和结构拓展，生成新的候选分子。随后结合分子对接、理化性质评估及 ADMET 预测，综合评估化合物的结合能力、药物相似性、药代动力学性质及潜在毒性。</p>
        <ul class="modal-list">
          <li>基于 ChEMBL 等数据库的相似性与骨架分析</li>
          <li>生成式模型驱动的骨架替换、片段修饰与结构拓展</li>
          <li>分子对接、理化性质评估与 ADMET 预测综合排序</li>
          <li>筛选更高活性、更优成药性和更好安全性的优化分子</li>
        </ul>
        <p class="modal-note"><strong>服务价值：</strong>快速拓展化学空间，提高先导化合物活性与选择性，降低药物研发风险，为后续实验验证提供高质量候选化合物。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询先导化合物优化</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-antibody': {
      kicker: '核心服务 · 抗体工程',
      title: '抗原–抗体亲和力成熟优化',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-antibody.webp" width="1200" height="750" alt="抗体亲和力成熟优化示意图"></figure>
        <p class="modal-meta"><strong>优化区域：</strong>抗体可变区 VH/VL，尤其是 CDR 区域</p>
        <p class="modal-text">抗体亲和力成熟是提升抗体结合能力和成药潜力的关键步骤。本服务基于 AI 驱动的抗体优化平台，通过对抗体可变区（VH/VL）尤其是 CDR 区域进行系统突变与结构评估，实现抗体结合亲和力的快速优化。</p>
        <p class="modal-text">平台结合序列设计、结构建模和能量计算，对数万级突变体进行高通量筛选，精准识别能够显著提升抗原结合能力的关键突变位点。优化过程中，首先对抗体–抗原复合物进行结构建模与界面分析，随后针对关键结合位点开展计算机辅助突变设计，并通过结合能评估和稳定性分析筛选高潜力候选抗体序列。</p>
        <ul class="modal-list">
          <li>抗体–抗原复合物结构建模与结合界面分析</li>
          <li>CDR 区域系统突变设计与数万级突变体高通量筛选</li>
          <li>结合能评估与稳定性分析，筛选高潜力候选序列</li>
          <li>获得更高亲和力、更好稳定性以及更低免疫原性的抗体分子</li>
        </ul>
        <p class="modal-note"><strong>服务优势与交付：</strong>周期短、成本低、命中率高，可结合免疫库筛选；交付优化后的抗体序列、结构模型及关键突变位点分析报告，广泛应用于治疗性抗体优化、抗体药物研发以及中和抗体设计等领域。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询抗体亲和力成熟</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-ppi': {
      kicker: '核心服务 · 相互作用预测',
      title: '蛋白–蛋白/核酸相互作用预测',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-ppi.webp" width="1200" height="750" alt="多层级蛋白互作预测流程示意图"></figure>
        <p class="modal-meta"><strong>流程：</strong>结构建模 → MegaDock 初筛 → HDock 精细对接 → AlphaFold 复合物验证</p>
        <p class="modal-text">蛋白互作预测服务基于结构生物学计算与多层级筛选策略构建高精度分析流程，可用于系统性识别潜在的蛋白–蛋白相互作用关系。首先根据目标蛋白氨基酸序列进行结构建模，获得高质量的诱饵蛋白三维结构，为后续对接分析提供可靠结构基础。</p>
        <ul class="modal-list">
          <li><strong>MegaDock 初筛：</strong>进行大规模蛋白对接计算，根据综合评分筛选出 Top200 潜在复合物</li>
          <li><strong>HDock 精细对接：</strong>开展更精细的结构对接与结合能评估，筛选结合能更优、结构更稳定的 Top10 复合物</li>
          <li><strong>AlphaFold 复合物验证：</strong>对候选复合物进行精确结构验证，并通过 pTM 与 ipTM 评分评估复合物整体稳定性与互作置信度</li>
        </ul>
        <p class="modal-note"><strong>服务价值：</strong>通过层层递进的计算策略显著提高蛋白互作预测的准确性与可靠性，为蛋白功能研究、信号通路解析、靶点发现及药物研发提供重要的结构信息与理论依据。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询蛋白互作预测</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'service-deploy': {
      kicker: '核心服务 · 软件部署',
      title: 'AI 生信程序软件部署',
      html: `
        <figure class="modal-figure"><img src="assets/images/service-deploy.webp" width="1200" height="750" alt="AlphaFold3 与蛋白复合物结构预测流程示意图"></figure>
        <p class="modal-meta"><strong>服务方式：</strong>专业工程师线下上门部署 ｜ <strong>适用环境：</strong>GPU/CPU 集群 · Linux 服务器 · 工作站</p>
        <p class="modal-text">随着高通量测序技术和计算结构生物学的发展，生物信息学分析对计算资源和软件环境的要求不断提高。许多科研机构和生物医药企业在搭建本地生信分析平台时，往往面临服务器环境复杂、软件依赖冲突、部署周期长以及维护困难等问题。</p>
        <p class="modal-text">针对这一需求，我们推出生物信息学服务器软件上门部署服务，由经验丰富的生物信息学工程师和系统工程师组成技术团队，可根据客户服务器配置进行定制化环境部署与软件安装，帮助客户快速构建稳定、高效的生物信息学计算平台。</p>
        <ul class="modal-list">
          <li>Linux 系统优化与服务器系统环境配置</li>
          <li>GPU 驱动与 CUDA 环境配置</li>
          <li>Conda / Mamba 环境管理</li>
          <li>Docker 或容器化部署</li>
          <li>高性能计算环境（SLURM 等）配置</li>
        </ul>
        <p class="modal-note"><strong>软件工具：</strong>支持蛋白结构预测、蛋白–蛋白对接、从头设计蛋白与蛋白互作预测等主流工具，详见页面“软件平台”板块。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询软件部署</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-nanjing': {
      kicker: '期刊论文 · Science Advances',
      title: '靶向大豆疫霉趋化性受体研发迷向剂预防病害',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-nanjing.webp" width="1200" height="750" alt="Science Advances 论文中趋化性受体与小分子抑制剂研究图示"></figure>
        <p class="modal-meta"><strong>期刊：</strong>Science Advances ｜ <strong>发表时间：</strong>2025 年 1 月 8 日<br><strong>英文标题：</strong><em>Blocking the isoflavone chemoreceptor in Phytophthora sojae to prevent disease</em></p>
        <p class="modal-text">本研究从分子机制层面系统阐明了疫霉菌的化学趋化性，并通过小分子筛选发现了 Esculetin 这一有效的趋化抑制剂。</p>
        <p class="modal-text">Esculetin 的高效性、安全性和环境友好性表明，其有望成为新一代植物保护剂，为农业病害防治提供了创新的解决方案。</p>
        <ul class="modal-list">
          <li>从分子机制层面解析疫霉菌的化学趋化性</li>
          <li>通过小分子筛选发现有效趋化抑制剂 Esculetin</li>
          <li>为环境友好型植物保护剂与农业病害防治提供新思路</li>
        </ul>
        <p class="modal-note"><strong>相关服务：</strong>分子对接 · 化合物虚拟筛选 · 分子动力学模拟</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询相似项目</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-beijing': {
      kicker: '期刊论文 · Frontiers in Pharmacology',
      title: '奥希替尼心脏不良反应及其作用机制研究',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-beijing.webp" width="1200" height="750" alt="Frontiers in Pharmacology 论文中网络药理学与分子对接分析图示"></figure>
        <p class="modal-meta"><strong>期刊：</strong>Frontiers in Pharmacology ｜ <strong>发表时间：</strong>2025 年 6 月 9 日<br><strong>英文标题：</strong><em>An integrated approach based on FDA adverse event reporting system, network pharmacology, molecular docking, and molecular dynamics simulation analysis to study the cardiac adverse reactions and mechanism of action</em></p>
        <p class="modal-text">该研究基于 FDA 不良事件数据库，结合网络药理学、分子对接和分子动力学模拟，系统分析了奥希替尼相关心脏毒性的特征及机制。</p>
        <p class="modal-text">结果表明，奥希替尼与心肌病、心功能障碍等不良反应显著相关，涉及 AKT1、EGFR、ALB 等关键靶点及 PI3K-Akt、MAPK 等信号通路。分子模拟结果显示其与核心蛋白具有稳定结合能力，提示奥希替尼可能通过多靶点和通路失调引发心脏毒性，为临床安全用药提供参考依据。</p>
        <ul class="modal-list">
          <li>FDA 不良事件报告系统数据挖掘</li>
          <li>网络药理学与关键靶点、通路富集分析</li>
          <li>分子对接与分子动力学模拟验证</li>
          <li>关键靶点涉及 AKT1、EGFR、ALB，信号通路涉及 PI3K-Akt、MAPK 等</li>
        </ul>
        <p class="modal-note"><strong>相关服务：</strong>网络药理/毒理学 · 分子对接 · 分子动力学模拟</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询相似项目</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-shanghai': {
      kicker: '合作案例 · 上海某医院',
      title: '抗病毒抗体亲和力成熟优化',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-shanghai.webp" width="1200" height="750" alt="抗体亲和力成熟案例 ELISA 结合曲线图"></figure>
        <p class="modal-meta"><strong>服务类型：</strong>抗原–抗体亲和力成熟优化 ｜ <strong>验证方式：</strong>ELISA 结合实验 · 中和实验</p>
        <p class="modal-text">在某抗病毒抗体优化项目中，客户提供了一条具有初步结合能力的抗体序列，但其对目标抗原的亲和力仍有提升空间。我们首先构建抗体–抗原复合物结构模型，并对结合界面进行分析，确定抗体 CDR 区域作为主要优化位点。</p>
        <p class="modal-text">随后通过 AI 驱动的饱和突变设计与结合能计算，对大量突变体进行高通量筛选，快速识别出能够显著增强结合能力的关键突变组合。</p>
        <p class="modal-text">计算结果显示，优化后的抗体结合自由能明显降低，预测亲和力提升约 10 倍以上。后续实验验证表明，该突变抗体在 ELISA 结合实验和中和实验中均表现出更强的抗原结合能力和中和活性。</p>
        <ul class="modal-list">
          <li>抗体–抗原复合物结构建模与结合界面分析</li>
          <li>CDR 区域饱和突变设计与结合能计算</li>
          <li>预测亲和力提升约 10 倍以上</li>
          <li>ELISA 结合实验与中和实验验证结合能力及中和活性</li>
        </ul>
        <p class="modal-note"><strong>案例启示：</strong>AI 辅助的抗体亲和力成熟策略能够在短周期内高效获得高亲和力抗体分子，显著提高抗体优化效率。</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询抗体优化</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-sichuan': {
      kicker: '合作案例 · 四川某大学',
      title: 'StSN2–StBIN2 互作调控马铃薯块茎休眠',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-sichuan.webp" width="1200" height="750" alt="StSN2–StBIN2 蛋白互作结构与分析结果图示"></figure>
        <p class="modal-meta"><strong>服务类型：</strong>AI 蛋白互作预测 · 蛋白–蛋白对接</p>
        <p class="modal-text">研究表明，StSN2 通过与油菜素内酯信号抑制因子 StBIN2 发生蛋白互作，共同调控 BR 和 ABA 信号通路，从而维持马铃薯块茎休眠状态。</p>
        <p class="modal-text">研究通过蛋白质组学筛选和多种分子生物学实验验证了 StSN2 与 StBIN2 之间的相互作用，并进一步发现 StBIN2 中的关键半胱氨酸残基在该互作过程中发挥重要作用。功能分析表明，StSN2–StBIN2 复合体能够增强 StBIN2 激酶活性，抑制 BR 信号通路关键转录因子 StBZR1 的表达，同时促进 ABA 信号通路相关基因（如 SnRK2 和 ABI5）的表达，从而在激素信号层面维持块茎休眠状态。</p>
        <p class="modal-text">结合 AI 蛋白互作预测产品服务，可利用深度学习结构预测和蛋白–蛋白对接算法，对潜在互作蛋白进行高通量筛选和结构层面的相互作用预测，从而在实验验证之前快速识别关键互作蛋白和功能位点，提高蛋白互作研究与功能机制解析的效率。</p>
        <ul class="modal-list">
          <li>蛋白互作预测与蛋白–蛋白对接</li>
          <li>深度学习结构预测与复合物结构评估</li>
          <li>高通量筛选潜在互作蛋白与关键功能位点</li>
        </ul>
        <p class="modal-note"><strong>相关服务：</strong>蛋白–蛋白/核酸相互作用预测 · 蛋白–蛋白对接 · 分子动力学模拟</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询蛋白互作预测</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-guangzhou': {
      kicker: '合作案例 · 广州某医学院',
      title: '目标蛋白–配体复合物动力学稳定性分析',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-guangzhou.webp" width="1200" height="750" alt="分子动力学模拟 RMSD 分析曲线图"></figure>
        <p class="modal-meta"><strong>服务类型：</strong>分子动力学模拟 ｜ <strong>分析指标：</strong>RMSD 等轨迹指标</p>
        <p class="modal-text">围绕目标蛋白–配体体系，我们提供从模拟体系构建、参数设置到长时间尺度分子动力学模拟的全流程计算支持。通过对轨迹进行 RMSD 等关键指标分析，评估复合物在模拟过程中的结构稳定性与结合行为。</p>
        <p class="modal-text">交付内容包括模拟轨迹数据、RMSD 分析图表及技术报告，帮助客户从原子层面理解配体结合对蛋白构象与稳定性的影响，为后续机制研究与实验设计提供依据。</p>
        <ul class="modal-list">
          <li>模拟体系构建与参数设置</li>
          <li>长时间尺度分子动力学模拟</li>
          <li>RMSD 等轨迹指标分析与图表绘制</li>
        </ul>
        <p class="modal-note"><strong>相关服务：</strong>分子动力学模拟 · 蛋白–化合物对接</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询分子动力学模拟</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    },

    'case-airforce': {
      kicker: '合作案例 · 某空军附属医院',
      title: '先导化合物优化与候选分子评估',
      html: `
        <figure class="modal-figure"><img src="assets/images/case-airforce.webp" width="1200" height="750" alt="先导化合物与靶标蛋白结合模式三维模型"></figure>
        <p class="modal-meta"><strong>服务类型：</strong>先导化合物优化 ｜ <strong>评估手段：</strong>分子对接 · 理化性质评估 · ADMET 预测</p>
        <p class="modal-text">针对客户提供的先导化合物，我们结合 AI 分子设计与基于结构的优化策略，对分子进行骨架替换、片段修饰与结构拓展，并通过分子对接评估其与靶标蛋白的结合模式与结合能力。</p>
        <p class="modal-text">同时结合理化性质评估与 ADMET 预测，对优化分子进行成药性与安全性综合排序，为客户后续实验验证提供高质量候选分子，助力提升先导化合物的活性、选择性与成药潜力。</p>
        <ul class="modal-list">
          <li>先导化合物结构分析与优化位点识别</li>
          <li>AI 分子设计与结构拓展</li>
          <li>分子对接、理化性质评估与 ADMET 预测综合排序</li>
        </ul>
        <p class="modal-note"><strong>相关服务：</strong>先导化合物优化 · 分子对接 · 药物 ADMET 预测</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">咨询先导化合物优化</a>
          <button type="button" class="btn btn-ghost" data-modal-close>关闭</button>
        </div>`
    }
  };
})();
