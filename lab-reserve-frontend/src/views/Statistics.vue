<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="32"><Monitor /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalDevices }}</div>
              <div class="stat-label">设备总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon :size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.availableDevices }}</div>
              <div class="stat-label">空闲设备</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon :size="32"><Loading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.inUseDevices }}</div>
              <div class="stat-label">使用中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)">
              <el-icon :size="32"><Tools /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.maintenanceDevices }}</div>
              <div class="stat-label">维修中</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="32"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalReservations }}</div>
              <div class="stat-label">总预约数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="32"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.totalUsers }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)">
              <el-icon :size="32"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.avgUtilization }}%</div>
              <div class="stat-label">平均利用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预约趋势分析</span>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                @change="handleQuery"
              />
            </div>
          </template>
          <div ref="reservationTrendChart" style="width: 100%; height: 400px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>设备利用率排行</span>
            </div>
          </template>
          <div ref="deviceUsageChart" style="width: 100%; height: 400px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>设备分类统计</span>
            </div>
          </template>
          <div ref="deviceCategoryChart" style="width: 100%; height: 400px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预约时段分布</span>
            </div>
          </template>
          <div ref="timeDistributionChart" style="width: 100%; height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import { getDeviceUsageStatistics, getReservationStatisticsByDate, getReservationStatisticsByDevice, getTotalUsers, getDeviceStatusStatistics, getReservationTimeDistribution } from '@/api/statistics'
import { Monitor, Calendar, User, DataLine, CircleCheck, Loading, Tools } from '@element-plus/icons-vue'

const reservationTrendChart = ref<HTMLDivElement>()
const deviceUsageChart = ref<HTMLDivElement>()
const deviceCategoryChart = ref<HTMLDivElement>()
const timeDistributionChart = ref<HTMLDivElement>()

const getTodayDate = () => {
  const today = new Date()
  const year = today.getFullYear()
  const month = String(today.getMonth() + 1).padStart(2, '0')
  const day = String(today.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const getMonthAgoDate = (days: number) => {
  const date = new Date()
  date.setDate(date.getDate() - days)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const dateRange = ref<string[]>([getMonthAgoDate(30), getTodayDate()])

let reservationTrendChartInstance: echarts.ECharts | null = null
let deviceUsageChartInstance: echarts.ECharts | null = null
let deviceCategoryChartInstance: echarts.ECharts | null = null
let timeDistributionChartInstance: echarts.ECharts | null = null

const overview = ref({
  totalDevices: 0,
  availableDevices: 0,
  inUseDevices: 0,
  maintenanceDevices: 0,
  totalReservations: 0,
  totalUsers: 0,
  avgUtilization: 0
})

const initCharts = () => {
  if (reservationTrendChart.value) {
    reservationTrendChartInstance = echarts.init(reservationTrendChart.value)
  }
  if (deviceUsageChart.value) {
    deviceUsageChartInstance = echarts.init(deviceUsageChart.value)
  }
  if (deviceCategoryChart.value) {
    deviceCategoryChartInstance = echarts.init(deviceCategoryChart.value)
  }
  if (timeDistributionChart.value) {
    timeDistributionChartInstance = echarts.init(timeDistributionChart.value)
  }
}

const handleQuery = async () => {
  const params: any = {}
  if (dateRange.value && dateRange.value.length === 2) {
    params.startDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }

  try {
    const deviceUsageRes = await getDeviceUsageStatistics(params)
    const reservationDateRes = await getReservationStatisticsByDate(params)
    const reservationDeviceRes = await getReservationStatisticsByDevice(params)
    const totalUsersRes = await getTotalUsers()
    const deviceStatusRes = await getDeviceStatusStatistics()
    const timeDistributionRes = await getReservationTimeDistribution(params)

    updateOverview(deviceUsageRes.data, reservationDateRes.data, totalUsersRes.data, deviceStatusRes.data)
    updateReservationTrendChart(reservationDateRes.data)
    updateDeviceUsageChart(deviceUsageRes.data)
    updateDeviceCategoryChart(deviceUsageRes.data)
    updateTimeDistributionChart(timeDistributionRes.data)
  } catch (error) {
    console.error(error)
  }
}

const updateOverview = (deviceUsageData: any[], reservationData: any[], totalUsers: number, deviceStatus: any) => {
  overview.value.totalDevices = deviceStatus.totalDevices
  overview.value.availableDevices = deviceStatus.availableDevices
  overview.value.inUseDevices = deviceStatus.inUseDevices
  overview.value.maintenanceDevices = deviceStatus.maintenanceDevices
  overview.value.totalReservations = reservationData.reduce((sum, item) => sum + item.reservationCount, 0)
  overview.value.totalUsers = totalUsers
  overview.value.avgUtilization = deviceUsageData.length > 0 
    ? Number((deviceUsageData.reduce((sum, item) => sum + item.utilizationRate, 0) / deviceUsageData.length).toFixed(1))
    : 0
}

const updateReservationTrendChart = (data: any[]) => {
  if (!reservationTrendChartInstance) return

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['总预约数', '已通过', '已完成'],
      textStyle: {
        color: '#666'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.map(item => item.date),
      axisLine: {
        lineStyle: {
          color: '#ddd'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          color: '#eee'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    series: [
      {
        name: '总预约数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#5470c6'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
              { offset: 1, color: 'rgba(84, 112, 198, 0.05)' }
            ]
          }
        },
        data: data.map(item => item.reservationCount)
      },
      {
        name: '已通过',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#91cc75'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(145, 204, 117, 0.3)' },
              { offset: 1, color: 'rgba(145, 204, 117, 0.05)' }
            ]
          }
        },
        data: data.map(item => item.approvedCount)
      },
      {
        name: '已完成',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#fac858'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(250, 200, 88, 0.3)' },
              { offset: 1, color: 'rgba(250, 200, 88, 0.05)' }
            ]
          }
        },
        data: data.map(item => item.completedCount)
      }
    ]
  }

  reservationTrendChartInstance.setOption(option)
}

const updateDeviceUsageChart = (data: any[]) => {
  if (!deviceUsageChartInstance) return

  if (!data || data.length === 0) {
    deviceUsageChartInstance.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#999',
          fontSize: 16
        }
      }
    })
    return
  }

  const sortedData = [...data].sort((a, b) => b.utilizationRate - a.utilizationRate).slice(0, 10)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: sortedData.map(item => item.deviceName),
      axisLabel: {
        interval: 0,
        rotate: 30,
        color: '#666'
      },
      axisLine: {
        lineStyle: {
          color: '#ddd'
        }
      }
    },
    yAxis: {
      type: 'value',
      name: '利用率(%)',
      max: 100,
      splitLine: {
        lineStyle: {
          color: '#eee'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    series: [
      {
        name: '利用率',
        type: 'bar',
        barWidth: '40%',
        itemStyle: {
          borderRadius: [5, 5, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ]
          }
        },
        data: sortedData.map(item => item.utilizationRate.toFixed(2))
      }
    ]
  }

  deviceUsageChartInstance.setOption(option)
}

const updateDeviceCategoryChart = (data: any[]) => {
  if (!deviceCategoryChartInstance) return

  if (!data || data.length === 0) {
    deviceCategoryChartInstance.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#999',
          fontSize: 16
        }
      }
    })
    return
  }

  const categoryMap: Record<string, number> = {}
  data.forEach(item => {
    const category = item.category || '其他'
    categoryMap[category] = (categoryMap[category] || 0) + 1
  })

  const categoryData = Object.keys(categoryMap).map(key => ({
    name: key,
    value: categoryMap[key]
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: {
        color: '#666'
      }
    },
    series: [
      {
        name: '设备分类',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData
      }
    ]
  }

  deviceCategoryChartInstance.setOption(option)
}

const updateTimeDistributionChart = (data: any[]) => {
  if (!timeDistributionChartInstance) return

  if (!data || data.length === 0) {
    timeDistributionChartInstance.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#999',
          fontSize: 16
        }
      }
    })
    return
  }

  const timeSlots = ['8:00-10:00', '10:00-12:00', '12:00-14:00', '14:00-16:00', '16:00-18:00', '18:00-20:00', '20:00-22:00']
  const timeData = new Array(7).fill(0)

  data.forEach(item => {
    const startTime = item.startTime
    const date = new Date(startTime)
    const hour = date.getHours()
    
    if (hour >= 8 && hour < 22) {
      const slotIndex = Math.min(Math.floor((hour - 8) / 2), 6)
      timeData[slotIndex] += 1
    }
  })

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: timeSlots,
      axisLine: {
        lineStyle: {
          color: '#ddd'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    yAxis: {
      type: 'value',
      splitLine: {
        lineStyle: {
          color: '#eee'
        }
      },
      axisLabel: {
        color: '#666'
      }
    },
    series: [
      {
        name: '预约数量',
        type: 'bar',
        barWidth: '50%',
        itemStyle: {
          borderRadius: [5, 5, 0, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#ee6666' },
              { offset: 1, color: '#73c0de' }
            ]
          }
        },
        data: timeData
      }
    ]
  }

  timeDistributionChartInstance.setOption(option)
}

const handleResize = () => {
  reservationTrendChartInstance?.resize()
  deviceUsageChartInstance?.resize()
  deviceCategoryChartInstance?.resize()
  timeDistributionChartInstance?.resize()
}

let refreshTimer: number | null = null

const refreshDeviceStatus = async () => {
  try {
    const deviceStatusRes = await getDeviceStatusStatistics()
    overview.value.totalDevices = deviceStatusRes.data.totalDevices
    overview.value.availableDevices = deviceStatusRes.data.availableDevices
    overview.value.inUseDevices = deviceStatusRes.data.inUseDevices
    overview.value.maintenanceDevices = deviceStatusRes.data.maintenanceDevices
  } catch (error) {
    console.error('刷新设备状态失败', error)
  }
}

onMounted(() => {
  initCharts()
  handleQuery()
  window.addEventListener('resize', handleResize)
  
  refreshTimer = window.setInterval(() => {
    refreshDeviceStatus()
  }, 30000)
})

onBeforeUnmount(() => {
  reservationTrendChartInstance?.dispose()
  deviceUsageChartInstance?.dispose()
  deviceCategoryChartInstance?.dispose()
  timeDistributionChartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
  
  if (refreshTimer !== null) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.stat-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-info {
  text-align: right;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.chart-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.chart-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #333;
}

:deep(.el-card__header) {
  border-bottom: 1px solid #eee;
  background: #fafafa;
  border-radius: 12px 12px 0 0;
}

:deep(.el-card__body) {
  padding: 20px;
}
</style>
