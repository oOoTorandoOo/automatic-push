/** @type {import('tailwindcss').Config} */
module.exports = {
    content: ['./index.html', './src/**/*.{html,js,ts,jsx,tsx,vue}'],
    theme: {
        colors: {
            white: '#ffffff',
            black: '#000000',
            main: '#333333',
            content: '#666666',
            muted: '#999999',
            light: '#e5e5e5',
            primary: {
                DEFAULT: '#f5b21b'
            },
            success: '#5ac725',
            warning: '#f9ae3d',
            error: '#f56c6c',
            info: '#909399',
            page: '#f6f6f6',
            xbg: {
                bg: '#FAFAFA',
                fg: '#09090B',
                muted: '#475569',
                border: '#E4E4E7',
                primary: '#18181B'
            }
        },
        fontSize: {
            xs: '24rpx',
            sm: '26rpx',
            base: '28rpx',
            lg: '30rpx',
            xl: '32rpx',
            '2xl': '34rpx',
            '3xl': '38rpx',
            '4xl': '40rpx',
            '5xl': '44rpx'
        }
    },
    plugins: [],
    corePlugins: {
        preflight: false
    }
}
