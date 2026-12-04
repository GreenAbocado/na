#!/bin/bash

# OIDC 공급자 추가, 도메인 인증서 발급
# 파라미터 스토어 추가(DB_USRENAME, DB_PASSWORD, CERTIFICATE_ARN, API_DOMAIN)

set -eu

SYSTEM=na
ENV=prod
REGION=ap-northeast-2

deploy() {
  local name=$1
  local file=$2;
  shift 2

  echo "==== ${SYSTEM}-${ENV}-${name} 배포 시작 ===="
  aws cloudformation deploy \
    --region "$REGION" \
    --stack-name "${SYSTEM}-${ENV}-${name}" \
    --template-file "$file" \
    --parameter-overrides SystemName="$SYSTEM" EnvName="$ENV" \
    --no-fail-on-empty-changeset \
    "$@"
}

deploy vpc vpc.yaml
deploy sg sg.yaml
deploy iam iam.yaml --capabilities CAPABILITY_NAMED_IAM
deploy rds rds.yaml
deploy ecr ecr.yaml
deploy alb alb.yaml
deploy ec2 ec2.yaml

# 초기 부팅 시 EC2에서 컨테이너 실행 X (IMAGE_TAG 파라미터 및 ECR 이미지 존재 X)
# -> CD 파이프라인으로 ECR push 및 IMAGE_TAG 파라미터 overwrite