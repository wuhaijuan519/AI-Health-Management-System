<template>
  <div class="container">
    <!-- 身体信息 -->
    <div class="box first-box">
      <div class="title">身体信息</div>
      <div class="content body-info-content">
        <div v-for="(item, index) in bodyInfoList" :key="index" class="info">
          <div class="label">{{ item.label }}：</div>
          <div class="value">
            {{ bodyInfo[item.key] }}
            <span v-if="item.unit" class="unit">{{ item.unit }}</span>
          </div>
        </div>
        <div class="info">
          <div class="label">BMI：</div>
          <div class="value">{{ bmiValue }}</div>
        </div>
      </div>
    </div>

    <!-- 疾病分析 -->
    <div class="box">
      <div class="title">疾病分析</div>
      <div class="content">
        <div class="info">
          <div class="label-vision">可能的疾病：</div>
          <div class="value">{{ riskText || "暂无明显风险" }}</div>
        </div>
        <div class="info">
          <div class="label-vision warning-label">注意：</div>
          <div class="value">
            以上风险只是根据您上传的身体数据进行最基本的分析，并不能作为真正的结果，不管有没有风险，都需要保持运动，如有不舒服的地方请马上就医。
          </div>
        </div>
      </div>
    </div>

    <!-- 基础能量消耗状况 -->
    <div class="box">
      <div class="title">基础能量消耗状况</div>
      <div class="content energy-content">
        <div class="progress-item">
          <el-progress
            type="circle"
            :percentage="Number(standardWeightRatio)"
            :show-text="true"
          />
          <p>体重达标率</p>
        </div>
        <div class="progress-item">
          <el-progress
            type="circle"
            :percentage="Number(bmrPercentage)"
            color="red"
            :show-text="true"
          />
          <p>基础代谢率</p>
        </div>
      </div>
      <div class="info" style="margin-top: 20px; text-align: center;">
        <div class="value">{{ energyAdvice }}</div>
      </div>
    </div>

    <!-- 肥胖分析 -->
    <div class="box">
      <div class="title">肥胖分析</div>
      <div class="content">
        <el-progress
          :percentage="bmiPercentage"
          :show-text="false"
          class="bmi-progress"
        />
        <div class="info" style="margin-top: 30px">
          <div class="label-vision">根据计算：</div>
          <div class="value">{{ healthRiskText }}</div>
        </div>
        <div class="info">
          <div class="label-vision">肥胖可能的风险：</div>
          <div class="value">{{ diseaseRiskText }}</div>
        </div>
      </div>
    </div>

    <!-- 生活习惯分析 -->
    <div class="box">
      <div class="title">生活习惯分析</div>
      <div class="content">
        <div class="info">
          <div class="label-vision">您的习惯如下：</div>
        </div>
        <div class="value habit-value">{{ habitsText }}</div>
        <div class="info" style="padding-top: 25px">
          <div class="label-vision">建议：</div>
          <div class="value">
            阅读运动知识，更好地了解运动的正确姿势和方法，通过了解运动的原理和科学知识，我们可以更好地制定运动计划，减少运动中的风险和不适，避免受伤和疾病的发生。
          </div>
        </div>
      </div>
    </div>

    <!-- 视力分析 -->
    <div class="box">
      <div class="title">视力分析</div>
      <div class="content">
        <div class="info">
          <div class="label-vision">您的视力为：</div>
          <div class="value">{{ bodyInfo.vision }} 度</div>
        </div>
        <div class="info">
          <div class="label-vision">近视等级：</div>
          <div class="value">{{ visionLevel }}</div>
        </div>
        <div class="info">
          <div class="label-vision">建议：</div>
          <div class="value">{{ visionSuggestionText }}</div>
        </div>
      </div>
    </div>

    <!-- 体型判断 -->
    <div class="box">
      <div class="title">体型判断</div>
      <div class="content">
        <div class="info">
          <div class="label-vision">您的体型属于：</div>
          <div class="value">{{ bodyTypeText }}</div>
        </div>
        <div class="info">
          <div class="label-vision">建议：</div>
          <div class="value">{{ bodyTypeSuggestionText }}</div>
        </div>
      </div>
    </div>

    <!-- 健康评分：加入网格布局，取消margin偏移 -->
    <div class="box box-score">
      <div class="title-score">健康评分</div>
      <div class="score-value">{{ healthScore }}</div>
    </div>
  </div>
</template>

<script>
import userApi from '@/api/userManage'

export default {
  name: 'HealthAnalysis',
  data() {
    return {
      bodyInfo: {},
      riskText: '',
      standardWeightRatio: 0,
      bmrPercentage: 0,
      habitsText: '',
      healthScore: 100,
      energyAdvice: ''
    }
  },
  computed: {
    bmiValue() {
      const weight = Number(this.bodyInfo.weight) || 0
      const height = Number(this.bodyInfo.height) || 0
      if (height === 0) return '0.00'
      const bmi = weight / (height * height)
      return bmi.toFixed(2)
    },
    bmiPercentage() {
      const bmi = Number(this.bmiValue)
      if (bmi <= 18.5) return 10
      if (bmi <= 24) return Math.round(((bmi - 18.5) / (24 - 18.5)) * 70) + 10
      if (bmi <= 35) return Math.round(((bmi - 24) / (35 - 24)) * 20) + 80
      return 100
    },
    visionLevel() {
      const vision = Number(this.bodyInfo.vision) || 0
      if (vision >= 600) return '高度近视'
      if (vision >= 300) return '中度近视'
      if (vision > 0 && vision < 300) return '轻度近视'
      if (vision >= 4.9 && vision <= 5.2) return '正常视力'
      return '视力异常'
    },
    visionSuggestionText() {
      const level = this.visionLevel
      const suggestions = {
        '高度近视': '建议定期检查眼底，避免剧烈运动，注意用眼卫生',
        '中度近视': '注意保护眼睛，定期检查视力，避免长时间用眼',
        '轻度近视': '加强户外活动，注意用眼距离和时间',
        '正常视力': '保持良好用眼习惯，定期检查视力',
        '视力异常': '建议就医检查，明确视力状况'
      }
      return suggestions[level] || '建议定期检查视力'
    },
    bodyTypeText() {
      const bmi = Number(this.bmiValue)
      if (bmi < 18.5) return '偏瘦体型'
      if (bmi < 24) return '正常体型'
      if (bmi < 28) return '超重体型'
      return '肥胖体型'
    },
    healthRiskText() {
      const type = this.bodyTypeText
      const texts = {
        '偏瘦体型': '体重偏轻，建议适当增加营养摄入',
        '正常体型': '您的体重正常，请保持健康生活',
        '超重体型': '您的体重过大，建议适当减重',
        '肥胖体型': '您的体重超标，建议科学减重'
      }
      return texts[type] || '建议保持健康体重'
    },
    diseaseRiskText() {
      const type = this.bodyTypeText
      const texts = {
        '偏瘦体型': '可能营养不足，免疫力下降，贫血风险增加',
        '正常体型': '风险较小，保持均衡饮食和适量运动',
        '超重体型': '高血压、高血脂、糖尿病风险增加，关节负担加重',
        '肥胖体型': '心脏病、中风、高血压、糖尿病、关节炎等风险显著增加'
      }
      return texts[type] || '保持健康生活方式降低风险'
    },
    bodyTypeSuggestionText() {
      const type = this.bodyTypeText
      const suggestions = {
        '偏瘦体型': '适当增加优质蛋白质摄入，结合力量训练增加肌肉量',
        '正常体型': '保持均衡饮食，规律运动，维持现有健康状态',
        '超重体型': '控制饮食热量，增加有氧运动，每周减重0.5-1kg',
        '肥胖体型': '建议寻求专业营养师和医师指导，制定科学减重计划'
      }
      return suggestions[type] || '根据体型调整生活方式'
    },
    bodyInfoList() {
      return [
        { label: '体重', key: 'weight', unit: 'kg' },
        { label: '身高', key: 'height', unit: 'm' },
        { label: '血糖', key: 'bloodSugar', unit: 'mmol/L' },
        { label: '血压', key: 'bloodPressure', unit: 'mmHg' },
        { label: '血脂', key: 'bloodLipid', unit: 'mmol/l' },
        { label: '心率', key: 'heartRate', unit: '次/分钟' },
        { label: '视力', key: 'vision', unit: '度' }
      ]
    }
  },
  created() {
    this.getBodyInfo()
  },
  methods: {
    async getBodyInfo() {
      try {
        const {data} = await userApi.getBodyInfo()
        if (!data || !data.bodyList || data.bodyList.length === 0) {
          this.bodyInfo = {
            weight: 70,
            height: 1.75,
            bloodSugar: 5.6,
            bloodPressure: '120/80',
            bloodLipid: 1.8,
            heartRate: 75,
            vision: 5.0,
            age: 30,
            sex: '男',
            drinking: false,
            smoking: false,
            exercise: true,
            sleepDuration: 7.5,
            sleepQuality: '良好',
            waterConsumption: 2000
          }
        } else {
          const [bodyInfo] = data.bodyList
          this.bodyInfo = bodyInfo
        }
        this.bodyInfo = {
          weight: this.bodyInfo.weight || 0,
          height: this.bodyInfo.height || 0,
          bloodSugar: this.bodyInfo.bloodSugar || 0,
          bloodPressure: this.bodyInfo.bloodPressure || '0/0',
          bloodLipid: this.bodyInfo.bloodLipid || 1.8,
          heartRate: this.bodyInfo.heartRate || 0,
          vision: this.bodyInfo.vision || 0,
          age: this.bodyInfo.age || 30,
          sex: this.bodyInfo.sex || this.bodyInfo.gender || '男',
          drinking: this.bodyInfo.drinking || false,
          smoking: this.bodyInfo.smoking || false,
          exercise: this.bodyInfo.exercise || true,
          sleepDuration: this.bodyInfo.sleepDuration || 7,
          sleepQuality: this.bodyInfo.sleepQuality || '一般',
          waterConsumption: this.bodyInfo.waterConsumption || 1500
        }
        this.calcDiseaseRisk()
        this.calcStandardWeightRatio()
        this.calcBMR()
        this.calcHabits()
        this.calcHealthScore()
        this.calcEnergyAdvice()
      } catch (error) {
        console.error('获取身体信息失败：', error)
        this.$message.error('获取身体信息失败，请稍后重试')
      }
    },
    calcDiseaseRisk() {
      const {bodyInfo} = this
      const risks = []
      let systolicBP = 0
      let diastolicBP = 0
      if (bodyInfo.bloodPressure && typeof bodyInfo.bloodPressure === 'string') {
        const bpParts = bodyInfo.bloodPressure.split('/')
        if (bpParts.length === 2) {
          systolicBP = parseFloat(bpParts[0]) || 0
          diastolicBP = parseFloat(bpParts[1]) || 0
        }
      }
      const riskConditions = [
        {condition: systolicBP >= 140 || diastolicBP >= 90, text: '高血压'},
        {condition: parseFloat(bodyInfo.bloodLipid) >= 2.3, text: '高血脂'},
        {condition: parseFloat(bodyInfo.bloodSugar) >= 7.0, text: '糖尿病'},
        {
          condition: bodyInfo.drinking === true || bodyInfo.drinking === '是' || (typeof bodyInfo.drinking === 'number' && bodyInfo.drinking > 3),
          text: '酗酒风险'
        },
        {
          condition: bodyInfo.exercise === false || bodyInfo.exercise === '否' || (typeof bodyInfo.exercise === 'number' && bodyInfo.exercise < 3),
          text: '缺乏运动'
        },
        {condition: parseFloat(bodyInfo.heartRate) > 100, text: '心率过快'},
        {
          condition: parseFloat(bodyInfo.sleepDuration) < 7 || bodyInfo.sleepQuality === '差' || bodyInfo.sleepQuality === 1,
          text: '睡眠不足'
        },
        {
          condition: bodyInfo.smoking === true || bodyInfo.smoking === '是' || (typeof bodyInfo.smoking === 'number' && bodyInfo.smoking > 0),
          text: '吸烟风险'
        },
        {condition: parseFloat(bodyInfo.vision) <= 4.8 && parseFloat(bodyInfo.vision) > 0, text: '视力问题'},
        {condition: parseFloat(bodyInfo.waterConsumption) < 1500, text: '饮水不足'},
        {condition: parseFloat(this.bmiValue) >= 28, text: '肥胖相关疾病'}
      ]
      riskConditions.forEach((item) => {
        if (item.condition === true) {
          risks.push(item.text)
        }
      })
      this.riskText = risks.length > 0 ? risks.join('，') : '暂无明显风险'
    },
    calcStandardWeightRatio() {
      const {height, weight} = this.bodyInfo
      if (!height || !weight || height === 0) {
        this.standardWeightRatio = 0
        return
      }
      const standardWeight = 22 * (height * height)
      const actualWeight = parseFloat(weight) || 0
      let ratio = (actualWeight / standardWeight) * 100
      ratio = Math.max(50, Math.min(ratio, 150))
      const normalizedRatio = 100 - Math.abs(100 - ratio)
      this.standardWeightRatio = Math.round(normalizedRatio)
    },
    calcBMR() {
      const {height, weight, age, sex} = this.bodyInfo
      const h = parseFloat(height) || 0
      const w = parseFloat(weight) || 0
      const a = parseInt(age) || 30
      if (h === 0 || w === 0) {
        this.bmrPercentage = 0
        return
      }
      let bmr
      if (sex === '男' || sex === 'male') {
        bmr = 88.362 + (13.397 * w) + (4.799 * h * 100) - (5.677 * a)
      } else {
        bmr = 447.593 + (9.247 * w) + (3.098 * h * 100) - (4.330 * a)
      }
      const minBMR = 1200
      const maxBMR = sex === '男' || sex === 'male' ? 2500 : 2200
      const normalizedBMR = Math.max(minBMR, Math.min(bmr, maxBMR))
      const percentage = Math.round(((normalizedBMR - minBMR) / (maxBMR - minBMR)) * 100)
      this.bmrPercentage = Math.max(0, Math.min(percentage, 100))
    },
    calcHabits() {
      const {bodyInfo} = this
      const habits = []
      const foodTypes = bodyInfo.foodTypes || '均衡'
      const foodTypeMap = {
        '蔬菜': '饮食偏素食',
        '水果': '爱吃水果',
        '肉类': '偏好肉类',
        '鱼类': '爱吃鱼类',
        '豆类': '喜欢豆制品',
        '谷物': '主食充足',
        '均衡': '饮食均衡'
      }
      if (foodTypeMap[foodTypes]) {
        habits.push(foodTypeMap[foodTypes])
      }
      const bloodSugar = parseFloat(bodyInfo.bloodSugar) || 0
      habits.push(bloodSugar > 6.1 ? '血糖偏高' : '血糖正常')
      let systolicBP = 0
      if (bodyInfo.bloodPressure && typeof bodyInfo.bloodPressure === 'string') {
        const bpParts = bodyInfo.bloodPressure.split('/')
        systolicBP = parseFloat(bpParts[0]) || 0
      }
      habits.push(systolicBP > 140 ? '血压偏高' : '血压正常')
      const heartRate = parseFloat(bodyInfo.heartRate) || 0
      habits.push(heartRate > 100 ? '心率偏快' : '心率正常')
      const sleepDuration = parseFloat(bodyInfo.sleepDuration) || 0
      habits.push(sleepDuration < 7 ? '睡眠不足' : '睡眠充足')
      habits.push(bodyInfo.smoking ? '有吸烟习惯' : '不吸烟')
      habits.push(bodyInfo.drinking ? '有饮酒习惯' : '不饮酒')
      habits.push(bodyInfo.exercise ? '有运动习惯' : '缺乏运动')
      const waterConsumption = parseFloat(bodyInfo.waterConsumption) || 0
      habits.push(waterConsumption < 1500 ? '饮水不足' : '饮水充足')
      this.habitsText = habits.join('，')
    },
    calcEnergyAdvice() {
      const bmr = this.bmrPercentage
      const weightRatio = this.standardWeightRatio
      let advice = ''
      if (bmr < 40) {
        advice += '基础代谢率偏低，建议增加肌肉量'
      } else if (bmr > 80) {
        advice += '基础代谢率较高，注意营养补充'
      } else {
        advice += '基础代谢率正常'
      }
      if (weightRatio < 85) {
        advice += '；体重偏轻，建议增加营养'
      } else if (weightRatio > 115) {
        advice += '；体重偏重，建议控制饮食'
      } else {
        advice += '；体重正常'
      }
      this.energyAdvice = advice
    },
    calcHealthScore() {
      let score = 100
      const {bodyInfo} = this
      const vision = parseFloat(bodyInfo.vision) || 0
      if (vision < 4.9) score -= 15
      else if (vision < 5.0) score -= 10
      const riskCount = this.riskText ? this.riskText.split('，').length : 0
      score -= riskCount * 3
      const bmi = Number(this.bmiValue)
      if (bmi < 18.5 || bmi > 24) score -= 10
      if (bmi > 28) score -= 15
      if (this.bmrPercentage < 40) score -= 10
      if (this.bmrPercentage > 90) score -= 5
      if (bodyInfo.exercise) score += 5
      if (!bodyInfo.smoking) score += 5
      if (!bodyInfo.drinking) score += 5
      this.healthScore = Math.max(0, Math.min(score, 100))
    }
  }
}
</script>

<style scoped>
/* 全局样式重置与统一 */
:deep(.el-progress-circle) {
  width: 120px !important;
  height: 120px !important;
}

/* 容器样式：3列网格布局，所有盒子等高对齐 */
.container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-auto-rows: 1fr;
  gap: 20px;
  min-height: 100vh;
  padding: 20px;
  box-sizing: border-box;
  text-align: center;
  background-color: #f5f5f5;
}

/* 盒子基础样式：统一内边距和对齐方式 */
.box {
  background-color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  position: relative;
  padding: 20px 15px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  text-align: center;
  transition: box-shadow 0.3s ease;
}

/* 盒子hover效果，提升交互性 */
.box:hover {
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

/* 身体信息盒子占2行 */
.first-box {
  grid-row: span 2;
}

/* 健康评分盒子：圆形样式，融入网格 */
.box-score {
  border-radius: 50%;
  background: linear-gradient(135deg, #ffdffa 0%, #f9e5f0 100%);
  width: 100%;
  max-width: 270px;
  height: auto;
  aspect-ratio: 1/1;
  justify-content: center;
  align-items: center;
  text-align: center;
  box-shadow: 0 4px 15px rgba(255, 200, 220, 0.3);
}

/* 大标题样式：保留原有字体，不设置等宽 */
.title {
  font-size: 25px;
  font-weight: 700;
  margin: 0 0 20px 0;
  text-shadow: 2px 2px 4px rgb(172, 244, 172);
  color: #2e7d32;
  text-align: center;
  width: 100%;
}

.title-score {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #424242;
  text-align: center;
}

.score-value {
  font-size: 40px;
  font-weight: 700;
  color: #212121;
  text-align: center;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

/* 内容区域样式 + 居中 */
.content {
  padding: 0;
  box-sizing: border-box;
  width: 100%;
  text-align: left;
}

/* 身体信息内容：单独处理 */
.body-info-content {
  margin: 0 auto;
  width: 90%;
  text-align: left;
}

.energy-content {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 10px 0;
  text-align: center;
  width: 100%;
}

.progress-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.progress-item p {
  font-size: 14px;
  margin-top: 10px;
  color: #757575;
  text-align: center;
  margin-bottom: 0;
}

/* 信息项样式：居中处理 */
.info {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  position: relative;
  margin-top: 50px;
  margin-left: auto;
  margin-right: auto;
  width: 95%;
  padding-bottom: 5px;
}

/* 下划线样式优化 */
.info::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background-color: #eeeeee;
}

/* 基础标签（.label）：设置等宽字体（盒子内小标题） */
.label {
  width: 90px;
  font-size: 20px;
  font-weight: 600;
  color: #000000;
  text-align: left;
  margin-right: 12px;
  flex-shrink: 0;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

/* 核心：.label-vision 设置等宽字体（盒子内小标题） */
.label-vision {
  font-size: 18px;
  font-weight: 600;
  color: #000000;
  min-width: 70px;
  text-align: left;
  margin-right: 5px;
  flex-shrink: 5;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

.warning-label {
  color: #d32f2f;
  font-weight: 700;
}

/* 数值样式 */
.value {
  font-size: 15px;
  color: #424242;
  display: flex;
  align-items: center;
  flex: 1;
  line-height: 1.5;
}

.habit-value {
  margin-left: auto;
  margin-right: auto;
  margin-top: 10px;
  width: 95%;
  text-align: center;
  font-size: 15px;
  color: #424242;
  line-height: 1.6;
}

/* 单位样式 */
.unit {
  font-size: 18px;
  font-weight: normal;
  margin-left: 5px;
  color: #9e9e9e;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
}

/* BMI进度条：居中处理 */
.bmi-progress {
  width: 80%;
  margin: 20px auto 30px auto;
}

/* 响应式布局：小屏幕时改为2列，超小屏幕1列 */
@media (max-width: 1200px) {
  .container {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .container {
    grid-template-columns: 1fr;
    padding: 10px;
  }

  .box-score {
    max-width: 200px;
  }
}
</style>
