FROM docker.elastic.co/elasticsearch/elasticsearch:8.18.8

# 安装IK分词器 (版本8.18.8，来自infinilabs官方源)
RUN elasticsearch-plugin install --batch \
    https://release.infinilabs.com/analysis-ik/stable/elasticsearch-analysis-ik-8.18.8.zip

# 设置数据目录权限
RUN chmod 777 /usr/share/elasticsearch/data
