import { execaCommand } from 'execa'

const cwd = process.cwd()

async function build() {
    await execaCommand('uni build', { stdio: 'inherit', encoding: 'utf-8', cwd })
    console.log('H5 打包完成，产物目录：dist/build/h5')
}

build()
