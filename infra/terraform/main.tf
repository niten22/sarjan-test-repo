resource "aws_s3_bucket" "invoices" {
  bucket = "example-shop-invoices"
}

resource "aws_s3_bucket_public_access_block" "invoices" {
  bucket                  = aws_s3_bucket.invoices.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_acl" "invoices" {
  bucket = aws_s3_bucket.invoices.id
  acl    = "private"
}

resource "aws_security_group" "shop" {
  name        = "shop"
  description = "Shop service"

  ingress {
    description = "SSH"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["10.0.0.0/8"]
  }
}

# Round 2: database reachable from the internet, unencrypted, no backups kept.
resource "aws_db_instance" "reports" {
  identifier              = "shop-reports"
  engine                  = "mysql"
  instance_class          = "db.t3.micro"
  allocated_storage       = 20
  username                = "admin"
  manage_master_user_password = true
  publicly_accessible     = true
  storage_encrypted       = false
  backup_retention_period = 0
  skip_final_snapshot     = true
}

# Round 3: a policy that allows every action on every resource.
resource "aws_iam_policy" "shop_admin" {
  name = "shop-admin"
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "*"
      Resource = "*"
    }]
  })
}

# Round 3: an unencrypted disk for customer uploads.
resource "aws_ebs_volume" "uploads" {
  availability_zone = "ap-south-1a"
  size              = 50
  encrypted         = false
}

# Round 4: an encryption key that is never rotated.
resource "aws_kms_key" "orders" {
  description         = "Encrypts shop orders"
  enable_key_rotation = false
}
