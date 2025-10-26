<template>
    <div class="product-form">
        <h2>상품 등록</h2>
        <div>
            <label>상품명</label>
            <input v-model="name" type="text" placeholder="상품 이름 입력" />
        </div>
        <div>
            <label>가격</label>
            <input v-model.number="price" type="number" placeholder="가격 입력" />
        </div>
        <div>
            <label>재고</label>
            <input v-model.number="stock" type="number" placeholder="재고 수" />
        </div>
        <div>
          <label>대표 이미지</label>
          <button @click="triggerFileInput">사진 추가</button>
          <input ref="fileInput" type="file" accept="image/*" style="display: none" @change="onThumbnailUpload"/>
        </div>
        <div v-if="thumbnailUrl">
          <img :src="thumbnailUrl" alt="대표 이미지 미리보기" />
        </div>        
        <div>
          <label>카테고리</label>
          <select v-model="categoryName">
            <option value="">선택하세요</option>
            <option value="TOP">TOP</option>
            <option value="BOTTOM">BOTTOM</option>
            <option value="SHOES">SHOES</option>
          </select>
        </div>                
        <div>
            <label>상세 설명</label>
            <div ref="editorContainer" class="editor"></div>
        </div>
        <button @click="submitProduct">상품 등록</button>
    </div>
    <button @click="getContent">html코드확인</button>

</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import Quill from 'quill'
import 'quill/dist/quill.snow.css'
import { useRouter } from 'vue-router'

const name = ref('')
const price = ref(0)
const stock = ref(0)
const filename = ref('')
const fileInput = ref('')
const thumbnailFile = ref('')
const thumbnailUrl = ref('')
const categoryName = ref('')
const editorContainer = ref(null)
const quill = ref(null)
const router = useRouter()


onMounted(() => {
  quill.value = new Quill(editorContainer.value, {
    theme: 'snow',
    modules: {
      toolbar: {
        container: [
          [{ header: [1, 2, false] }],
          ['bold', 'italic', 'underline'],
          ['image','code-block'],
          [{ list: 'ordered' }, { list: 'bullet' }],
        ]
      },
    },
  })

})


async function submitProduct(){
    const imgs = quill.value.root.querySelectorAll('img')
    const uploadedImages = []
    
    if(imgs.length != 0){
        const uploadPromises = Array.from(imgs).map(async (img, index) => {
            if (img.src.startsWith('data:')) {
            const blob = await (await fetch(img.src)).blob()
            const file = new File([blob], `image_${index}.png`, { type: blob.type })
            const formData = new FormData()
            formData.append('file', file)

            try {
                const res = await axios.post('http://localhost:8085/images', formData, {
                headers: { 'Content-Type': 'multipart/form-data' },
                })
                const imageName = res.data
                uploadedImages.push(imageName)
                img.src = `http://localhost:8085/images/${imageName}`
            } catch (err) {
                console.error('이미지 업로드 실패:', err)
            }
            }
        })
        await Promise.all(uploadPromises)
    }

    const htmlContent = quill.value.root.innerHTML

    try{
        const response = await axios.post('http://localhost:8001/products',{
            name: name.value,
            price: price.value,
            stock: stock.value,
            categoryName: categoryName.value,
            thumbnailUrl: thumbnailUrl.value,
            htmlContent: htmlContent
        })

        alert('성품이 등록되었습니다.')
    } catch (error){
        console.error('상품 등록 실패: ',error)
        
        await Promise.all(uploadedImages.map(imgName =>
          axios.delete(`http://localhost:8085/images/${imgName}`)
          .catch(err => console.error('이미지 삭제 실패:', err))
        ))

        // 대표 이미지 삭제
        if(filename.value){
          try {
            await axios.delete(`http://localhost:8087/images/${filename.value}`)
            console.log('서버 이미지 삭제 완료')
          } catch (deleteError) {
            console.error('서버 이미지 삭제 실패:', deleteError)
          }
        }
    }
    router.go(0)
 
}

const triggerFileInput = () => {
  fileInput.value.click()
}

// thumbnail 파일  
const onThumbnailUpload = async (event) => { 
  const file = event.target.files[0] 
  if(!file) return

  thumbnailFile.value = file

  const formData = new FormData()
  formData.append('file',file)

  try{
    // 파일 업로드 요청
    const res = await axios.post('http://localhost:8085/images',formData,{
      headers: {'Content-Type':'multipart/form-data'}
    })

    // 서버에서 반환된 filename
    filename.value = res.data

    // thumbnaul URL 생성
    thumbnailUrl.value = `http://localhost:8085/images/${filename.value}`
    console.log("섬네일URL: " + thumbnailUrl.value)
  } catch (error){
    alert("대표 이지미 업로드 실패: ", error)
  }
}

function getContent() {
  return console.log(quill.value.root.innerHTML)
}
</script>



<style>
.product-form {
  max-width: 600px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.editor {
  height: 200px;
  background: #fff;
}
</style>
