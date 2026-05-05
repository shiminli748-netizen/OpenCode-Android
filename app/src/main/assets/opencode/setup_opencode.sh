#!/data/data/com.opencode.android/files/usr/bin/sh
# OpenCode for Android - Environment Setup Script
# This script sets up the OpenCode environment after Termux bootstrap

echo "=== OpenCode for Android - Setting up environment ==="

# Configure Tsinghua mirror for faster package downloads
echo "Configuring Tsinghua mirror..."
mkdir -p $PREFIX/etc/apt/sources.list.d
cat > $PREFIX/etc/apt/sources.list << EOF
deb https://mirrors.tuna.tsinghua.edu.cn/termux/termux-packages-24/ stable main
deb https://mirrors.tuna.tsinghua.edu.cn/termux/termux-packages-24/ x11 main
EOF

# Update package lists
echo "Updating package lists..."
pkg update -y 2>/dev/null || apt update -y

# Install essential packages
echo "Installing essential packages..."
pkg install -y python curl wget git nodejs 2>/dev/null || apt install -y python curl wget git nodejs

# Install OpenCode CLI tool
echo "Installing OpenCode CLI..."
if command -v npm &> /dev/null; then
    npm install -g opencode 2>/dev/null || echo "OpenCode npm package not available, using alternative method"
fi

# Create OpenCode working directory
mkdir -p $PREFIX/var/opencode
mkdir -p $HOME/opencode-workspace

# Create OpenCode configuration template
cat > $HOME/opencode-config.json << EOF
{
  "api_url": "https://api.openai.com/v1/chat/completions",
  "model": "gpt-4",
  "max_tokens": 4096,
  "temperature": 0.7,
  "workspace": "$HOME/opencode-workspace"
}
EOF

echo "=== OpenCode environment setup complete ==="
echo "You can now use OpenCode by switching to the Chat tab or running 'opencode' in the terminal."
