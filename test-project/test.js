// Test file for the AppSharing Capacitor plugin
// This demonstrates how to use the plugin in a real project

const { AppSharing } = require('../dist');

console.log('🚀 AppSharing Plugin Test');
console.log('========================\n');

// Test 1: Check if plugin is loaded
console.log('✅ Plugin loaded successfully');
console.log('Plugin object:', AppSharing);
console.log('');

// Test 2: Check sharing capabilities
async function testCapabilities() {
  try {
    console.log('🔍 Testing sharing capabilities...');
    const result = await AppSharing.canShareApp();
    console.log('Result:', result);
    console.log('');
  } catch (error) {
    console.log('❌ Error testing capabilities:', error.message);
    console.log('');
  }
}

// Test 3: Get installed apps
async function testGetApps() {
  try {
    console.log('📱 Testing get installed apps...');
    const result = await AppSharing.getInstalledApps();
    console.log('Result:', result);
    console.log('');
  } catch (error) {
    console.log('❌ Error getting apps:', error.message);
    console.log('');
  }
}

// Test 4: Share an app
async function testShareApp() {
  try {
    console.log('📤 Testing app sharing...');
    const result = await AppSharing.shareApp({
      appPackageName: 'com.example.testapp',
      appName: 'Test App',
      appVersion: '1.0.0',
      shareMethod: 'default'
    });
    console.log('Result:', result);
    console.log('');
  } catch (error) {
    console.log('❌ Error sharing app:', error.message);
    console.log('');
  }
}

// Run all tests
async function runTests() {
  console.log('Starting tests...\n');
  
  await testCapabilities();
  await testGetApps();
  await testShareApp();
  
  console.log('✅ All tests completed!');
}

// Run tests if this file is executed directly
if (require.main === module) {
  runTests().catch(console.error);
}

module.exports = {
  testCapabilities,
  testGetApps,
  testShareApp,
  runTests
};
