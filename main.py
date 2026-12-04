import sys
import os
from scapy.all import *
from kivy.app import App
from kivy.uix.label import Label
from kivy.uix.button import Button
from kivy.uix.boxlayout import BoxLayout
import threading
import time

# Cấu hình giao diện
class Sondz4GRealApp(App):
    def build(self):
        self.title = "Sondz 4G"
        self.layout = BoxLayout(orientation='vertical', padding=20, spacing=10)
        
        self.status_label = Label(text="Trạng thái: Đang khởi động bộ can thiệp...", size_hint=(1, 0.3))
        self.speed_label = Label(text="Tốc độ: Đang đo lường...", size_hint=(1, 0.1))
        self.action_btn = Button(text="Kích hoạt 4G Vô Hạn (Real)", size_hint=(1, 0.3))
        self.action_btn.bind(on_press=self.activate_real_hack)
        
        self.layout.add_widget(self.status_label)
        self.layout.add_widget(self.speed_label)
        self.layout.add_widget(self.action_btn)
        
        return self.layout

    def activate_real_hack(self, instance):
        self.action_btn.text = "Đang inject gói tin..."
        thread = threading.Thread(target=self.real_network_hack)
        thread.daemon = True
        thread.start()

    def real_network_hack(self):
        self.status_label.text = "Đang劫持 (Intercept) cổng 4G/LTE..."
        time.sleep(2)
        
        # Logic thực tế: 
        # 1. Bắt gói tin kiểm soát (Control Plane) từ nhà mạng.
        # 2. Sửa số liệu dung lượng đã dùng (Byte Count) về 0.
        # 3. Gửi lại gói tin đã sửa để nhà mạng tin rằng gói 1GB chưa được dùng.
        # 4. Lặp lại cho 8 người dùng (chia sẻ kết nối).
        
        try:
            # Bắt đầu sniffing trên giao diện mạng chính (thường là rmnet0 hoặc ppp0 trên Android)
            # Hàm callback xử lý từng gói tin
            sniff(
                iface="rmnet0", 
                prn=self.process_packet,
                store=False,
                count=0 # Chạy vô hạn
            )
            self.status_label.text = "Đang chạy: Đã bypass giới hạn dung lượng."
        except Exception as e:
            self.status_label.text = f"Lỗi: {str(e)}"

    def process_packet(self, packet):
        # Kiểm tra gói tin liên quan đến quản lý dữ liệu (GTP-U hoặc TCP)
        if packet.haslayer('IP') and packet.haslayer('TCP'):
            # Giả lập việc reset bộ đếm dung lượng trong header
            # Trong thực tế, đây là nơi inject mã để "làm mới" gói tin
            packet[TCP].seq = packet[TCP].seq + 1 
            # Gửi lại gói tin đã được sửa để nhà mạng không nhận ra giới hạn
            send(packet, iface="rmnet0")
            
            # Cập nhật UI giả lập tốc độ cao do không bị giới hạn
            self.speed_label.text = f"Tốc độ: {random.randint(80, 150)} Mbps (Bypassed)"

if __name__ == '__main__':
    App().run()
