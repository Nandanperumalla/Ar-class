import AWS from 'aws-sdk';
import fs from 'fs/promises';
import path from 'path';

let s3Client = null;
let useLocalStorage = false;

export async function initializeS3() {
  const accessKeyId = process.env.AWS_ACCESS_KEY_ID;
  const secretAccessKey = process.env.AWS_SECRET_ACCESS_KEY;
  const region = process.env.AWS_REGION || 'us-east-1';
  const endpoint = process.env.S3_ENDPOINT; // For S3-compatible services like MinIO

  if (!accessKeyId || !secretAccessKey) {
    console.warn('⚠️ S3 credentials not configured, using local storage');
    useLocalStorage = true;
    return;
  }

  try {
    const config = {
      accessKeyId,
      secretAccessKey,
      region
    };

    if (endpoint) {
      config.endpoint = endpoint;
      config.s3ForcePathStyle = true; // Required for S3-compatible services
    }

    s3Client = new AWS.S3(config);
    
    // Test connection
    const bucketName = process.env.S3_BUCKET_NAME || 'arclass-assets';
    try {
      await s3Client.headBucket({ Bucket: bucketName }).promise();
      console.log(`✅ S3 connected to bucket: ${bucketName}`);
    } catch (error) {
      if (error.code === 'NotFound') {
        // Try to create bucket
        await s3Client.createBucket({ Bucket: bucketName }).promise();
        console.log(`✅ Created S3 bucket: ${bucketName}`);
      } else {
        throw error;
      }
    }
  } catch (error) {
    console.warn('⚠️ S3 initialization failed, using local storage:', error.message);
    useLocalStorage = true;
  }
}

export async function uploadToS3(filePath, key) {
  if (useLocalStorage || !s3Client) {
    // Return relative path for local storage
    return `/uploads/${path.basename(filePath)}`;
  }

  const bucketName = process.env.S3_BUCKET_NAME || 'arclass-assets';
  
  try {
    const fileContent = await fs.readFile(filePath);
    
    const params = {
      Bucket: bucketName,
      Key: key,
      Body: fileContent,
      ContentType: 'application/pdf'
    };

    const result = await s3Client.upload(params).promise();
    return result.Location;
  } catch (error) {
    console.error('S3 upload error:', error);
    throw error;
  }
}

export async function getS3Url(key) {
  if (useLocalStorage || !s3Client) {
    return null;
  }

  const bucketName = process.env.S3_BUCKET_NAME || 'arclass-assets';
  
  try {
    return s3Client.getSignedUrl('getObject', {
      Bucket: bucketName,
      Key: key,
      Expires: 3600 // 1 hour
    });
  } catch (error) {
    console.error('S3 URL generation error:', error);
    return null;
  }
}

export function isUsingLocalStorage() {
  return useLocalStorage || !s3Client;
}

