import mongoose from 'mongoose';

let dbConnected = false;

export async function initializeDatabase() {
  if (dbConnected) {
    return;
  }

  const mongoUri = process.env.MONGODB_URI || 'mongodb://localhost:27017/arclass';
  
  try {
    await mongoose.connect(mongoUri, {
      useNewUrlParser: true,
      useUnifiedTopology: true,
    });
    dbConnected = true;
    console.log('✅ MongoDB connected');
  } catch (error) {
    console.error('❌ MongoDB connection error:', error);
    // For development, we'll continue without MongoDB if not available
    if (process.env.NODE_ENV === 'production') {
      throw error;
    } else {
      console.warn('⚠️ Continuing without MongoDB (development mode)');
    }
  }
}

export function isDatabaseConnected() {
  return dbConnected && mongoose.connection.readyState === 1;
}

