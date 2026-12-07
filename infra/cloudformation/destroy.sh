#!/bin/bash

set -eu

SYSTEM=na
ENV=prod
REGION=ap-northeast-2

destroy() {
  local stack="${SYSTEM}-${ENV}-$1"

  echo "==== ${stack} 삭제 시작 ===="
  aws cloudformation delete-stack --region "$REGION" --stack-name "$stack"
  aws cloudformation wait stack-delete-complete --region "$REGION" --stack-name "$stack"
  echo "==== ${stack} 삭제 완료 ===="
}

destroy ec2
destroy alb
destroy ecr
destroy rds
destroy iam
destroy sg
destroy vpc

# RDS 스냅샷 생성, ECR 이미지 포함 삭제 처리