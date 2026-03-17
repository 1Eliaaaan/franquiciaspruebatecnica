# =============================================
# Terraform - AWS Infrastructure for Franchise API
# =============================================
# This configuration provisions:
#   1. An ECR repository for the Docker image
#   2. An RDS PostgreSQL instance
#   3. A security group for database access
# =============================================

terraform {
  required_version = ">= 1.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

# ── Provider ─────────────────────────────────────────
provider "aws" {
  region = var.aws_region
}

# ── Variables ────────────────────────────────────────
variable "aws_region" {
  description = "AWS region for resources"
  type        = string
  default     = "us-east-1"
}

variable "db_name" {
  description = "Name of the PostgreSQL database"
  type        = string
  default     = "franchise_db"
}

variable "db_username" {
  description = "Master username for the RDS instance"
  type        = string
  default     = "postgres"
}

variable "db_password" {
  description = "Master password for the RDS instance"
  type        = string
  sensitive   = true
}

variable "environment" {
  description = "Environment tag (e.g., dev, staging, prod)"
  type        = string
  default     = "dev"
}

# ── Data Sources ─────────────────────────────────────
data "aws_vpc" "default" {
  default = true
}

# ── ECR Repository ───────────────────────────────────
resource "aws_ecr_repository" "franchise_api" {
  name                 = "franchise-api"
  image_tag_mutability = "MUTABLE"
  force_delete         = true

  image_scanning_configuration {
    scan_on_push = true
  }

  tags = {
    Name        = "franchise-api"
    Environment = var.environment
  }
}

# ── Security Group for RDS ───────────────────────────
resource "aws_security_group" "rds_sg" {
  name        = "franchise-rds-sg"
  description = "Allow PostgreSQL inbound traffic"
  vpc_id      = data.aws_vpc.default.id

  ingress {
    description = "PostgreSQL"
    from_port   = 5432
    to_port     = 5432
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"] # Restrict in production
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }

  tags = {
    Name        = "franchise-rds-sg"
    Environment = var.environment
  }
}

# ── RDS PostgreSQL Instance ──────────────────────────
resource "aws_db_instance" "franchise_db" {
  identifier = "franchise-db"

  engine         = "postgres"
  engine_version = "15.4"
  instance_class = "db.t3.micro"

  allocated_storage     = 20
  max_allocated_storage = 50
  storage_type          = "gp3"

  db_name  = var.db_name
  username = var.db_username
  password = var.db_password

  vpc_security_group_ids = [aws_security_group.rds_sg.id]

  publicly_accessible    = true # Set to false in production
  skip_final_snapshot    = true
  deletion_protection    = false
  backup_retention_period = 7

  tags = {
    Name        = "franchise-db"
    Environment = var.environment
  }
}

# ── Outputs ──────────────────────────────────────────
output "ecr_repository_url" {
  description = "URL of the ECR repository"
  value       = aws_ecr_repository.franchise_api.repository_url
}

output "rds_endpoint" {
  description = "Endpoint of the RDS instance"
  value       = aws_db_instance.franchise_db.endpoint
}

output "rds_connection_string" {
  description = "R2DBC connection string for the application"
  value       = "r2dbc:postgresql://${aws_db_instance.franchise_db.endpoint}/${var.db_name}"
}
